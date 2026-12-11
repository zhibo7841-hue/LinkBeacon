package com.networktoolbox

import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.LocaleList
import android.os.ParcelFileDescriptor
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.core.os.LocaleListCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.networktoolbox.core.common.diagnostic.*
import com.networktoolbox.core.common.history.HistoryRecord
import com.networktoolbox.core.common.history.HistoryType
import com.networktoolbox.feature.report.diagnostic.v2.AutomaticDiagnosticHistorySnapshotSerializer
import com.networktoolbox.feature.report.diagnostic.v2.orchestration.DiagnosticRunEvidence
import com.networktoolbox.feature.report.diagnostic.v4.DefaultDiagnosticAnalyzerV4
import com.networktoolbox.feature.report.domain.AutomaticDiagnosticResult
import com.networktoolbox.feature.report.presentation.ReportLocalizationContext
import com.networktoolbox.feature.report.presentation.ReportTextFormat
import com.networktoolbox.feature.report.presentation.ReportUiState
import com.networktoolbox.feature.report.presentation.ReportStatus
import com.networktoolbox.feature.dashboard.R as DashboardR
import com.networktoolbox.feature.report.R as ReportR
import com.networktoolbox.feature.report.ui.ReportScreen
import com.networktoolbox.core.common.history.HistoryWriteOutcome
import com.networktoolbox.core.designsystem.NetworkToolboxTheme
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import java.io.File
import java.util.Locale
import javax.inject.Inject
import org.junit.*
import org.junit.Assert.*

/** Fake network/storage, real Activity locales, clipboard and Android PDF renderer. */
@HiltAndroidTest
class DynamicReportLocalizationTest {
    @get:Rule(order = 0) val hilt = HiltAndroidRule(this)
    @get:Rule(order = 1) val compose = createAndroidComposeRule<MainActivity>()
    @Inject lateinit var fixture: RecreationFixture
    @Inject lateinit var history: RecreationHistory
    private var originalLocale = ""

    @Before fun setup() {
        hilt.inject()
        originalLocale = AppCompatDelegate.getApplicationLocales().toLanguageTags()
    }

    @After fun restore() = locale(originalLocale)

    private fun locale(tag: String) {
        compose.activityRule.scenario.onActivity {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
        }
        android.os.SystemClock.sleep(700)
        compose.waitForIdle()
    }

    private fun click(text: String) {
        val node = compose.onAllNodesWithText(text).onFirst()
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    private fun snapshot(): AutomaticDiagnosticResult {
        val observation = DiagnosticObservation("active", DiagnosticObservationCode.ACTIVE_NETWORK_AVAILABLE,
            DiagnosticStage.NETWORK_STATE, DiagnosticObservationSource.NETWORK_REPOSITORY,
            DiagnosticObservationValue.BooleanValue(false), 1700000000000)
        val evidence = DiagnosticRunEvidence(DiagnosticRunStatus.COMPLETED, 1700000000000, 1700000000100,
            100, null, DiagnosticNetworkSummary(DiagnosticConnectionType.WIFI,
                listOf("192.168.1.20", "2001:db8:1234:5678:9abc:def0:1234:5678"),
                24, "192.168.1.1", listOf("2001:db8::53")), listOf(observation), listOf(
                DiagnosticCheck(DiagnosticCheckCode.NETWORK_STATE, DiagnosticStage.NETWORK_STATE,
                    DiagnosticCheckStatus.FAIL, DiagnosticSeverity.ERROR, "设备当前没有活动网络。",
                    evidenceObservationIds = listOf("active"),
                    summaryMessage = DiagnosticText("check_detail_network_absent", "设备当前没有活动网络。")),
            ), DiagnosticIntent())
        return AutomaticDiagnosticResult(evidence, DefaultDiagnosticAnalyzerV4().analyze(evidence))
    }

    @Test fun sameHistoryIdAcrossLocalesCopyDoesNotProbeOrWrite() {
        val record = AutomaticDiagnosticHistorySnapshotSerializer.toHistoryRecord(snapshot()).copy(id = 83001)
        history.records.value = listOf(record)
        locale("zh-Hans")
        compose.onNodeWithContentDescription("打开菜单").performClick()
        click("检测历史")
        click(record.summary)
        for (tag in listOf("en", "id", "es", "pt-BR", "zh-Hans", "en")) {
            locale(tag)
            compose.activityRule.scenario.onActivity {
                assertEquals(83001L, ViewModelProvider(it)[SavedReportViewModel::class.java].uiState.value.id)
            }
            val expected = when (tag) { "es" -> "Ninguna red activa disponible"; "pt-BR" -> "Nenhuma rede ativa disponível"; "id" -> "Tidak ada jaringan aktif yang tersedia"; "en" -> "No active network available"; else -> "没有可用的活动网络" }
            compose.onAllNodesWithText(expected).onFirst().assertExists()
        }
        click("Export report")
        click("Copy text")
        // Dialog dismissal/locale recreation can briefly leave no focused window.
        // Android 12 rejects clipboard reads then; wait for the real host focus.
        compose.waitUntil(timeoutMillis = 5_000) {
            var focused = false
            compose.activityRule.scenario.onActivity { focused = it.hasWindowFocus() }
            focused
        }
        compose.activityRule.scenario.onActivity {
            val text = (it.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                .primaryClip!!.getItemAt(0).text.toString()
            assertTrue(text.contains("No active network available"))
            assertTrue(text.contains("192.168.1.20"))
            assertFalse(text.contains("设备当前没有活动网络"))
            assertNull(ViewModelProvider(it)[PdfExportViewModel::class.java].requestId)
        }
        assertEquals(listOf(record), history.records.value)
        assertEquals(0, history.writes)
        assertEquals(0, fixture.diagnosticStarts)
        assertEquals(0, fixture.pingStarts)
        assertEquals(0, fixture.scanStarts)
    }

    @Test fun bilingualTextActionsUseFrozenHistoryFactsAndNeverProbeOrWrite() {
        val original = snapshot()
        val stored = AutomaticDiagnosticHistorySnapshotSerializer.toHistoryRecord(original).copy(id = 130001)
        history.records.value = listOf(stored)
        for (tag in listOf("en", "id", "es", "pt-BR", "zh-Hans")) {
            locale(tag)
            val captured = mutableListOf<Triple<String, ReportTextFormat, String>>()
            compose.activity.setContent {
                NetworkToolboxTheme {
                    ReportScreen(ReportUiState(), context = com.networktoolbox.feature.report.presentation.ReportPresentationContext.SAVED_REPORT,
                        restoredAutomaticResult = original,
                        onRunCheck = { fail("History must not run diagnosis") }, onStopCheck = {}, onBack = {},
                        onSaveText = { text, format, file -> captured += Triple(text, format, file) },
                        onShareText = { text, format, file -> captured += Triple(text, format, file) })
                }
            }
            val resources = compose.activity.resources
            val export = resources.getString(com.networktoolbox.feature.report.R.string.report_export)
            val actions = listOf(
                com.networktoolbox.feature.report.R.string.report_save_txt,
                com.networktoolbox.feature.report.R.string.report_share_txt,
                com.networktoolbox.feature.report.R.string.report_save_markdown,
                com.networktoolbox.feature.report.R.string.report_share_markdown,
            )
            for (action in actions.map { resources.getString(it) }) {
                click(export)
                click(action)
            }
            assertEquals(4, captured.size)
            assertEquals(captured[0], captured[1])
            assertEquals(captured[2], captured[3])
            for ((text, format, file) in captured) {
                assertTrue(file.endsWith(".${format.extension}"))
                assertTrue(text.contains("192.168.1.20"))
                assertTrue(text.contains("2001:db8::53"))
                assertEquals(text, text.toByteArray(Charsets.UTF_8).toString(Charsets.UTF_8))
                val expected = when (tag) {
                    "en" -> "No active network available"
                    "es" -> "Ninguna red activa disponible"
                    "pt-BR" -> "Nenhuma rede ativa disponível"
                    "id" -> "Tidak ada jaringan aktif yang tersedia"
                    else -> "没有可用的活动网络"
                }
                assertTrue(text.contains(expected))
                if (tag in setOf("id", "es", "pt-BR")) {
                    val directory = File(compose.activity.filesDir, "task211/$tag").apply { mkdirs() }
                    File(directory, "diagnosis.${format.extension}").writeText(text)
                }
            }
        }
        assertEquals(listOf(stored), history.records.value)
        assertEquals(0, history.writes)
        assertEquals(0, fixture.diagnosticStarts)
        assertEquals(0, fixture.pingStarts)
        assertEquals(0, fixture.scanStarts)
    }

    @Test fun failedLocalHistoryWriteShowsFeedbackButKeepsReportAndExports() {
        val report = snapshot().copy(historyWriteOutcome = HistoryWriteOutcome.FAILED)
        for (tag in listOf("en", "zh-Hans")) {
            locale(tag)
            compose.activity.setContent {
                NetworkToolboxTheme {
                    ReportScreen(ReportUiState(ReportStatus.Completed(report)),
                        onRunCheck = {}, onStopCheck = {}, onBack = {})
                }
            }
            compose.onNodeWithText(if (tag == "en")
                "Diagnosis completed, but this report could not be saved to local history. You can still export the current report."
                else "诊断已完成，但未能保存到本地历史。仍可导出当前报告。").performScrollTo().assertExists()
            compose.onNodeWithText(if (tag == "en") "Export report" else "导出报告").performScrollTo().assertHasClickAction()
        }
    }

    @Test fun consecutiveTextSharesKeepBothFileProviderUrisReadable() {
        val context = compose.activity.applicationContext
        val cache = TextReportShareCache(context.cacheDir)
        val name = "task130-provider.txt"
        val first = cache.write("Original 原始报告", ReportTextFormat.TXT, name)
        val firstUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", first)
        val second = cache.write("Later 后续报告", ReportTextFormat.TXT, name)
        val secondUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", second)
        try {
            assertNotEquals(firstUri, secondUri)
            assertEquals("content", firstUri.scheme)
            assertEquals("Original 原始报告", context.contentResolver.openInputStream(firstUri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() })
            assertEquals("Later 后续报告", context.contentResolver.openInputStream(secondUri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() })
        } finally {
            first.delete(); first.parentFile?.delete()
            second.delete(); second.parentFile?.delete()
        }
    }

    private fun assertFullText(value: String) {
        val node = compose.onAllNodesWithText(value, useUnmergedTree = true).onFirst()
        node.performScrollTo().assertIsDisplayed()
        val layouts = mutableListOf<TextLayoutResult>()
        node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        val layout = layouts.single()
        // Compare painted lines with the Text node. The paragraph constraint can
        // be wider than its contents even when every character is visible.
        val bounds = node.getUnclippedBoundsInRoot()
        val density = node.fetchSemanticsNode().layoutInfo.density.density
        val width = (bounds.right - bounds.left).value * density
        val height = (bounds.bottom - bounds.top).value * density
        for (line in 0 until layout.lineCount) {
            assertTrue("$value: horizontal clipping on line $line",
                layout.getLineLeft(line) >= -0.5f && layout.getLineRight(line) <= width + 0.5f)
            assertTrue("$value: vertical clipping on line $line", layout.getLineBottom(line) <= height + 0.5f)
        }
        assertFalse(value, (0 until layout.lineCount).any(layout::isLineEllipsized))
        assertEquals(value, value.length, layout.getLineEnd(layout.lineCount - 1))
    }

    @Test fun recentConclusionsFitAcrossFiveLanguages() {
        val base = snapshot()
        val diagnosis = requireNotNull(base.analysis.diagnosis)
        val titles = mapOf(
            "diagnosis_normal_title" to ReportR.string.diagnosis_normal_title,
            "diagnosis_no_network_title" to ReportR.string.diagnosis_no_network_title,
            "diagnosis_network_changed_title" to ReportR.string.diagnosis_network_changed_title,
            "diagnosis_incomplete_title" to ReportR.string.diagnosis_incomplete_title,
            "diagnosis_limited_title" to ReportR.string.diagnosis_limited_title,
            "diagnosis_attention_title" to ReportR.string.diagnosis_attention_title,
            "diagnosis_unknown_title" to ReportR.string.diagnosis_unknown_title,
        )
        for (tag in listOf("en", "zh-Hans", "id", "es", "pt-BR")) {
            locale(tag)
            for ((key, id) in titles) {
                val sample = diagnosis.copy(messages = diagnosis.messages +
                    ("title" to DiagnosticText(key, diagnosis.title)))
                val result = base.copy(analysis = base.analysis.copy(diagnosis = sample))
                history.records.value = listOf(AutomaticDiagnosticHistorySnapshotSerializer.toHistoryRecord(result))
                val expected = compose.activity.getString(id)
                compose.waitUntil(5_000) {
                    compose.onAllNodesWithText(expected, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
                }
                assertFullText(expected)
            }
        }
        assertEquals(0, fixture.diagnosticStarts)
        assertEquals(0, history.writes)
    }

    @Test fun affectedToolDescriptionsAndBrazilianScanActionsFit() {
        val cases = mapOf(
            "id" to listOf(DashboardR.string.home_ping_help),
            "es" to listOf(DashboardR.string.home_tcp_help, DashboardR.string.home_port_scan_help,
                DashboardR.string.home_tls_check_help, DashboardR.string.home_diagnosis_help,
                DashboardR.string.home_website_diagnostics_help),
            "pt-BR" to listOf(DashboardR.string.home_port_scan_help, DashboardR.string.home_tls_check_help),
        )
        locale("id")
        click(compose.activity.getString(R.string.shell_tools))
        for ((tag, descriptions) in cases) {
            locale(tag)
            descriptions.forEach { assertFullText(compose.activity.getString(it)) }
        }
        click(compose.activity.getString(DashboardR.string.home_lan))
        assertFullText("Nenhuma varredura nesta rede")
        assertFullText("Iniciar varredura")
        click(compose.activity.getString(R.string.shell_devices))
        assertFullText("Nenhuma varredura nesta rede")
        assertFullText("Iniciar varredura")
        assertEquals(0, fixture.scanStarts)
        assertEquals(0, history.writes)
    }

    @Test fun recentDiagnosisUsesLocalizedStableTypeWithoutRewritingStoredRecord() {
        val record = AutomaticDiagnosticHistorySnapshotSerializer.toHistoryRecord(snapshot()).copy(
            id = 84_001L,
            title = "网络诊断",
        )
        history.records.value = listOf(record)

        locale("en")
        compose.onNodeWithText("Network Diagnosis").performScrollTo().assertExists()
        compose.onNodeWithText("网络诊断").assertDoesNotExist()
        compose.onNodeWithText("No available network connection").assertExists()
        assertEquals(listOf(record), history.records.value)

        locale("zh-Hans")
        compose.onNodeWithText("网络诊断").performScrollTo().assertExists()
        compose.onNodeWithText("设备当前没有可用网络").assertExists()
        assertEquals(listOf(record), history.records.value)
        assertEquals(0, history.writes)
        assertEquals(0, fixture.diagnosticStarts)
        assertEquals(0, fixture.pingStarts)
        assertEquals(0, fixture.scanStarts)
    }

    @Test fun lanHistoryHidesLegacyToolNameAndKeepsLocalizedStructuredSummary() {
        val record = HistoryRecord(
            id = 84_002L,
            timestamp = 1_789_680_240_000L,
            type = HistoryType.LAN_SCAN,
            title = "局域网扫描",
            summary = "10.0.1.0/24 · 发现 10 台设备",
            detailJson = """{"schemaVersion":1,"status":"COMPLETED","discoveredCount":10,"durationMs":18900}""",
        )
        history.records.value = listOf(record)

        locale("en")
        compose.onNodeWithContentDescription("Open menu").performClick()
        click("History")
        compose.onNodeWithText("LAN Scanner").assertExists()
        compose.onNodeWithText("局域网扫描").assertDoesNotExist()
        compose.onNodeWithText("10 devices found · 18.9 s").assertExists()
        assertEquals(listOf(record), history.records.value)

        locale("zh-Hans")
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("局域网扫描").fetchSemanticsNodes().size == 1
        }
        compose.onNodeWithText("LAN Scanner").assertDoesNotExist()
        compose.onNodeWithText("发现 10 台设备 · 18.9 秒").assertExists()
        for ((tag, expected) in mapOf(
            "id" to "10 perangkat ditemukan · 18,9 dtk",
            "es" to "10 dispositivos encontrados · 18,9 s",
            "es-MX" to "10 dispositivos encontrados · 18.9 s",
            "pt-BR" to "10 dispositivos encontrados · 18,9 s",
        )) {
            locale(tag)
            assertFullText(expected)
        }
        locale("")
        val systemLocale = android.content.res.Resources.getSystem().configuration.locales[0]
        val systemLabels = compose.activity.createConfigurationContext(
            Configuration(compose.activity.resources.configuration).apply { setLocale(systemLocale) }
        )
        val systemSummary = systemLabels.getString(
            com.networktoolbox.feature.history.R.string.history_dynamic_lan_duration, 10, 18.9,
        )
        assertFullText(systemSummary)
        assertEquals(listOf(record), history.records.value)
        assertEquals(0, history.writes)
        assertEquals(0, fixture.diagnosticStarts)
        assertEquals(0, fixture.pingStarts)
        assertEquals(0, fixture.scanStarts)
    }

    @Test fun fiveNativePdfVariantsAndFrozenLocale() {
        val base = snapshot()
        val diagnosis = requireNotNull(base.analysis.diagnosis)
        fun legacy(text: String) = base.copy(analysis = base.analysis.copy(
            diagnosis = diagnosis.copy(title = text, explanation = text, messages = emptyMap()),
        ))
        val long = base.copy(analysis = base.analysis.copy(findings = (1..16).map {
            base.analysis.findings.first().copy(title = "Finding $it",
                description = ("Long technical evidence for a host and suggested troubleshooting. ").repeat(12),
                messages = emptyMap())
        }))
        val variants = listOf(
            Triple("spanish", "es", base), Triple("brazilian", "pt-BR", base),
            Triple("indonesian", "id", base), Triple("chinese", "zh-Hans", base), Triple("english", "en", base),
            Triple("english-chinese-name", "en", legacy("Device: 主力机")),
            Triple("long-english", "en", long),
            Triple("legacy-mixed", "en", legacy("旧中文记录：CONNECTION_REFUSED，不等于互联网故障。")),
        )
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.getExternalFilesDir(null), "task083").apply { mkdirs() }
        variants.forEach { (name, tag, result) ->
            val configuration = Configuration(context.resources.configuration).apply {
                setLocales(LocaleList(Locale.forLanguageTag(tag)))
            }
            val frozen = ReportLocalizationContext.capture(context.createConfigurationContext(configuration))
            // Test-only reflection keeps cross-module internal formatter APIs internal.
            val presentation = invokeObject("DiagnosticPresentationMapper", "forLive", result, frozen)
            val text = invokeObject("DiagnosticReportTextFormatter", "formatReport", presentation, frozen) as String
            val bytes = invokeObject("DiagnosticReportPdfRenderer", "render", presentation, frozen) as ByteArray
            assertTrue(bytes.size > 1000)
            assertEquals("%PDF", bytes.take(4).toByteArray().decodeToString())
            File(directory, "$name.pdf").writeBytes(bytes)
            File(directory, "$name.txt").writeText(text)
            locale(if (tag == "en") "zh-Hans" else "en")
            assertEquals(text, invokeObject("DiagnosticReportTextFormatter", "formatReport", presentation, frozen))
            if (name == "spanish") assertTrue(text.contains("Ninguna red activa disponible"))
            if (name == "brazilian") assertTrue(text.contains("Nenhuma rede ativa disponível"))
            if (name == "indonesian") assertTrue(text.contains("Tidak ada jaringan aktif yang tersedia"))
            if (name == "english-chinese-name") assertTrue(text.contains("主力机"))
            if (name == "legacy-mixed") assertTrue(text.contains("旧中文记录：CONNECTION_REFUSED"))
        }
        assertEquals(0, fixture.diagnosticStarts)
        assertEquals(0, history.writes)
    }

    /** Opt-in acceptance of exact PDFs exported by the real app through SAF. */
    @Test fun openSavedExportPdfsOnDevice() {
        Assume.assumeTrue(InstrumentationRegistry.getArguments().getString("savedPdf") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.getExternalFilesDir(null), "task083")
        for (name in listOf("live-en", "live-zh", "chinese", "english", "english-chinese-name", "long-english", "legacy-mixed")) {
            val file = File(directory, "$name.pdf")
            assertTrue(file.length() > 1000)
            PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)).use { pdf ->
                assertTrue(pdf.pageCount > 0)
                pdf.openPage(0).use { page ->
                    val bitmap = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    if (name == "chinese") {
                        // The Latin brand precedes the CJK title. A valid PDF alone did
                        // not catch a reader dropping this small embedded font subset.
                        var darkPixels = 0
                        for (y in 84 until 118) for (x in 84 until 260) {
                            val pixel = bitmap.getPixel(x, y)
                            if (android.graphics.Color.alpha(pixel) > 128 &&
                                android.graphics.Color.red(pixel) < 100) darkPixels++
                        }
                        assertTrue("Mixed title must retain its Latin brand", darkPixels > 100)
                    }
                    File(directory, "$name-native.png").outputStream().use {
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                    }
                    bitmap.recycle()
                }
            }
        }
        assertEquals(0, history.writes)
        assertEquals(0, fixture.diagnosticStarts)
    }

    private fun invokeObject(name: String, method: String, vararg arguments: Any): Any {
        val type = Class.forName("com.networktoolbox.feature.report.presentation.$name")
        val instance = type.getField("INSTANCE").get(null)
        return requireNotNull(type.methods.single { it.name == method && it.parameterCount == arguments.size }
            .invoke(instance, *arguments))
    }
}
