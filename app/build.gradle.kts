import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.hilt.android)
}

val keystorePropertiesFile = rootProject.file("key.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.isFile) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

android {
    namespace = "com.networktoolbox"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.networktoolbox"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 13
        versionName = "0.10.1"

        // Keep dependency locales from shadowing supported fallback languages.
        resourceConfigurations += listOf("en", "b+zh+Hans", "in", "es", "pt-rBR")

        testInstrumentationRunner = "com.networktoolbox.RecreationTestRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("release") {
            val storeFilePath = keystoreProperties.getProperty("storeFile")
            if (!storeFilePath.isNullOrBlank()) {
                storeFile = rootProject.file(storeFilePath)
            }
            storePassword = keystoreProperties.getProperty("storePassword")
            keyAlias = keystoreProperties.getProperty("keyAlias")
            keyPassword = keystoreProperties.getProperty("keyPassword")
        }
    }

    buildTypes {
        debug {
            // Opt-in isolated device QA: never replace an installed signed release or its data.
            if (providers.gradleProperty("wifiAnalyzerQa").isPresent) {
                applicationIdSuffix = ".wifiqa"
            }
            if (providers.gradleProperty("recognitionQa").isPresent) {
                applicationIdSuffix = ".task168"
            }
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    // Private scope is packaged only into an explicitly opted-in instrumentation APK.
    if (providers.gradleProperty("lanAuditQa").isPresent) {
        check(providers.gradleProperty("wifiAnalyzerQa").isPresent)
        sourceSets.getByName("androidTest").assets.srcDir(rootProject.file("build/task160/task161-authorization/assets"))
    }
    // Experimental protocol code is shared only by JVM/instrumentation tests.
    if (providers.gradleProperty("recognitionQa").isPresent) {
        // Explicitly isolated, debug-only experiment. No private assets or protocol code in release.
        sourceSets.getByName("debug").apply {
            java.srcDirs("src/recognitionQa/java", "src/recognitionQaCore/java", "src/nbstatTest/java")
            manifest.srcFile("src/recognitionQa/AndroidManifest.xml")
            assets.srcDir(rootProject.file(when {
                providers.gradleProperty("categoryQa").isPresent -> "build/task171/authorization"
                providers.gradleProperty("wsdQa").isPresent -> "build/task170/authorization"
                else -> "build/task168/authorization"
            }))
        }
        sourceSets.getByName("androidTest").java.srcDir("src/recognitionQaTest/java")
        if (providers.gradleProperty("categoryQa").isPresent) {
            sourceSets.getByName("androidTest").assets.srcDir(rootProject.file("build/task171/replay"))
        }
    } else {
        sourceSets.getByName("test").java.srcDirs("src/nbstatTest/java", "src/recognitionQaCore/java")
        sourceSets.getByName("androidTest").java.srcDir("src/nbstatTest/java")
    }
    if (providers.gradleProperty("nbstatQa").isPresent) {
        check(providers.gradleProperty("wifiAnalyzerQa").isPresent)
        sourceSets.getByName("androidTest").assets.srcDir(rootProject.file("build/task162/authorization/assets"))
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    jvmToolchain(17)
}

kapt {
    correctErrorTypes = true
}

// AGP's lint source model includes Hilt's AndroidTest generated Java. Finish its
// producer before analysis, including when lint and AndroidTest assembly share
// one invocation; otherwise K2 lint can read a temporarily missing supplier file.
tasks.matching {
    it.name in setOf("lintAnalyzeDebug", "lintAnalyzeDebugUnitTest", "lintAnalyzeDebugAndroidTest")
}.configureEach {
    dependsOn("hiltJavaCompileDebugAndroidTest")
}

// The parity test reads source XML across feature modules. Track those files so
// value-only translation edits cannot leave the resource check UP-TO-DATE.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    inputs.files(rootProject.fileTree(rootProject.projectDir) {
        include("app/src/main/res/values*/*.xml")
        include("core/designsystem/src/main/res/values*/*.xml")
        include("feature/*/src/main/res/values*/*.xml")
    }).withPropertyName("coreUiLocalizationResources")
}

dependencies {
    implementation(project(":feature:dashboard"))
    implementation(project(":feature:dns"))
    implementation(project(":feature:history"))
    implementation(project(":feature:lanscan"))
    implementation(project(":feature:traceroute"))
    implementation(project(":feature:webdiagnostics"))
    implementation(project(":feature:wifi"))
    implementation(project(":feature:rdap"))
    implementation(project(":feature:port"))
    implementation(project(":feature:ping"))
    implementation(project(":feature:report"))
    implementation(project(":feature:subnet"))
    implementation(project(":core:common"))
    implementation(project(":core:database"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:network"))
    implementation(project(":core:permission"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.activity.ktx)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.runtime)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    implementation(libs.com.google.dagger.hilt.android)
    kapt(libs.com.google.dagger.hilt.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.room.runtime) // QA-only isolated production Room path.
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.com.google.dagger.hilt.android.testing)
    kaptAndroidTest(libs.com.google.dagger.hilt.compiler)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
