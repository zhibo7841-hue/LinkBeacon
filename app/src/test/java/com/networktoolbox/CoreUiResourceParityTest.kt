package com.networktoolbox

import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.*
import org.junit.Test
import org.w3c.dom.Element

/** Validate shipped resources, not a second translation catalogue. */
class CoreUiResourceParityTest {
    private val root = generateSequence(File(System.getProperty("user.dir"))) { it.parentFile }
        .first { File(it, "settings.gradle.kts").exists() }
    private val modules = listOf("app", "core/designsystem", "feature/dashboard", "feature/lanscan",
        "feature/ping", "feature/dns", "feature/port", "feature/traceroute", "feature/subnet",
        "feature/history", "feature/report", "feature/wifi", "feature/rdap", "feature/webdiagnostics")

    private val locales = mapOf(
        "values" to "en", "values-b+zh+Hans" to "zh-Hans", "values-in" to "id",
        "values-es" to "es", "values-pt-rBR" to "pt-BR",
    )

    @Test fun localizedKeysQuantitiesAndPlaceholdersMatch() {
        for (module in modules) {
            val en = entries(File(root, "$module/src/main/res/values"))
            for ((directory, tag) in locales) {
                val values = entries(File(root, "$module/src/main/res/$directory"))
                assertEquals("$module:$tag resource names", en.keys.map { it.substringBefore("/") }.toSet(),
                    values.keys.map { it.substringBefore("/") }.toSet())
                for ((key, value) in values) {
                    val reference = en[key] ?: en.getValue(key.substringBefore("/") + "/other")
                    assertEquals("$module:$tag:$key arguments", signature(reference), signature(value))
                }
                for (name in en.keys.filter { it.endsWith("/other") }.map { it.substringBefore("/") }) {
                    assertTrue("$module:$tag:$name other", "$name/other" in values)
                    if (tag in setOf("en", "es", "pt-BR")) {
                        assertTrue("$module:$tag:$name one", "$name/one" in values)
                    }
                }
            }
            for ((key, value) in en) if (key != "language_chinese")
                assertFalse("$module:$key English default contains Chinese", Regex("[一-龥]").containsMatchIn(value))
        }
    }

    @Test fun formatsAreValidInEachLocale() {
        for (module in modules) for ((locale, tag) in locales) {
            val values = entries(File(root, "$module/src/main/res/$locale"))
            values.forEach { (key, value) -> signature(value) // also rejects unmatched percent escapes
                val matches = format.findAll(value).filter { it.groupValues[4] != "%" }.toList()
                val args = arrayOfNulls<Any>(matches.maxOfOrNull { it.groupValues[1].toInt() } ?: 0)
                matches.forEach {
                    args[it.groupValues[1].toInt() - 1] = when (it.groupValues[3]) {
                        "d" -> 2
                        "f" -> 2.5
                        else -> "example"
                    }
                }
                try { String.format(Locale.forLanguageTag(tag), value, *args) }
                catch (error: Exception) { fail("$module:$locale:$key invalid format: $error") }
            }
        }
    }

    @Test fun structuredHistoryTypeLabelsMatchTheEnglishAndChineseContracts() {
        val appEnglish = entries(File(root, "app/src/main/res/values"))
        val appChinese = entries(File(root, "app/src/main/res/values-b+zh+Hans"))
        val historyEnglish = entries(File(root, "feature/history/src/main/res/values"))
        val historyChinese = entries(File(root, "feature/history/src/main/res/values-b+zh+Hans"))

        mapOf(
            "app_ui_type_report" to ("Network Diagnosis" to "网络诊断"),
            "app_ui_type_dns" to ("DNS Lookup" to "DNS 查询"),
            "app_ui_type_tcp" to ("TCP Port Check" to "TCP 端口检测"),
        ).forEach { (key, expected) ->
            assertEquals("app:$key English", expected.first, appEnglish[key])
            assertEquals("app:$key Chinese", expected.second, appChinese[key])
        }
        mapOf(
            "history_diagnosis" to ("Network Diagnosis" to "网络诊断"),
            "history_dns" to ("DNS Lookup" to "DNS 查询"),
            "history_tcp" to ("TCP Port Check" to "TCP 端口检测"),
        ).forEach { (key, expected) ->
            assertEquals("history:$key English", expected.first, historyEnglish[key])
            assertEquals("history:$key Chinese", expected.second, historyChinese[key])
        }
    }

    private val format = Regex("%(?:(\\d+)\\$([.\\d]*)([sdf])|(%))")

    private fun signature(value: String): List<String> {
        val matches = format.findAll(value).toList()
        assertFalse("Unescaped/invalid percent in $value", format.replace(value, "").contains('%'))
        return matches.filter { it.groupValues[4] != "%" }.map { it.groupValues[1] + ":" + it.groupValues[3] }.sorted()
    }

    private fun entries(directory: File): Map<String, String> = buildMap {
        directory.listFiles().orEmpty().filter { it.extension == "xml" }.forEach { file ->
            val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            val children = document.documentElement.childNodes
            for (index in 0 until children.length) {
                val element = children.item(index) as? Element ?: continue
                if (element.getAttribute("translatable") == "false") continue
                val name = element.getAttribute("name")
                when (element.tagName) {
                    "string" -> assertNull("Duplicate $name", put(name, element.textContent))
                    "plurals" -> {
                        val items = element.getElementsByTagName("item")
                        for (itemIndex in 0 until items.length) {
                            val item = items.item(itemIndex) as Element
                            val key = name + "/" + item.getAttribute("quantity")
                            assertNull("Duplicate $key", put(key, item.textContent))
                        }
                    }
                }
            }
        }
    }
}
