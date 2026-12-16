plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

layout.buildDirectory.set(rootProject.layout.projectDirectory.dir("../../build/android/app"))

android {
    namespace = "info.zhuoyin.calendarwidget"
    compileSdk = 35

    defaultConfig {
        applicationId = "info.zhuoyin.calendarwidget"
        minSdk = 26
        targetSdk = 35
        val buildNumber = providers.gradleProperty("releaseNumber").orNull
        versionCode = buildNumber?.toInt()?.plus(1) ?: 1
        versionName = buildNumber?.let { "1.0.$it" } ?: "1.0"
    }

    // Both widget languages must be available offline after installation.
    bundle.language.enableSplit = false

    sourceSets {
        getByName("main") {
            manifest.srcFile("AndroidManifest.xml")
            java.setSrcDirs(listOf("java", rootProject.file("../shared/java")))
            res.setSrcDirs(listOf("res"))
        }
        getByName("test") {
            java.setSrcDirs(listOf(
                rootProject.file("../../tests/android/app/java"),
                rootProject.file("../../tests/shared/java"),
            ))
        }
    }

    testOptions.unitTests.isIncludeAndroidResources = true

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.15.1")
}
