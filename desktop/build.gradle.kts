import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val pkgVersion = rootProject.extra["equinoxDesktopPackageVersion"] as String
val buildStamp = rootProject.extra["equinoxDesktopBuildStamp"] as String

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(project(":sharedUi"))
    implementation(compose.desktop.currentOs)
    implementation("org.jetbrains.compose.material3:material3:1.7.3")
    implementation("org.jetbrains.compose.material:material-icons-extended:1.7.3")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.0.4")
    implementation("com.github.TeamNewPipe:NewPipeExtractor:v0.26.3")

    // JNA + JNA Platform for libmpv-2.dll, Windows DWM title bar, and Global Media Keys
    implementation("net.java.dev.jna:jna:5.15.0")
    implementation("net.java.dev.jna:jna-platform:5.15.0")

    testImplementation(kotlin("test"))
    testImplementation("junit:junit:4.13.2")
}

val generateDesktopBuildInfo by tasks.registering {
    val outDir = layout.buildDirectory.dir("generated/source/buildinfo/kotlin")
    inputs.property("buildStamp", buildStamp)
    outputs.dir(outDir)
    doLast {
        val pkgDir = outDir.get().asFile.resolve("com/personal/equinox/desktop")
        pkgDir.mkdirs()
        pkgDir.resolve("DesktopBuildInfo.kt").writeText(
            """
            package com.personal.equinox.desktop

            object DesktopBuildInfo {
                const val CHANNEL: String = "Alpha"
                const val BUILD_STAMP: String = "$buildStamp"
                const val DISPLAY_VERSION: String = "Alpha"
                const val DESKTOP_REPO: String = "MeksWo/Equinox-Desktop"
                const val ANDROID_REPO: String = "MeksWo/Equinox"
                const val DESKTOP_REPO_URL: String = "https://github.com/MeksWo/Equinox-Desktop"
                const val ANDROID_REPO_URL: String = "https://github.com/MeksWo/Equinox"
            }
            """.trimIndent() + "\n"
        )
    }
}

sourceSets.named("main") {
    kotlin.srcDir(generateDesktopBuildInfo)
}

compose.desktop {
    application {
        mainClass = "com.personal.equinox.desktop.MainKt"

        jvmArgs += listOf(
            "-Xmx768m",
            "-Dfile.encoding=UTF-8",
            "-Dskiko.vsync.enabled=true",
        )

        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Exe)
            packageName = "Equinox"
            packageVersion = pkgVersion
            description = "Equinox Music Desktop (Alpha)"
            vendor = "Equinox"
            copyright = "GNU GPL-3.0"
            licenseFile.set(rootProject.file("LICENSE"))

            appResourcesRootDir.set(project.layout.projectDirectory.dir("appResources"))

            modules(
                "java.base",
                "java.desktop",
                "java.logging",
                "java.management",
                "java.naming",
                "java.net.http",
                "java.prefs",
                "java.sql",
                "jdk.crypto.ec",
                "jdk.httpserver",
                "jdk.unsupported",
            )

            windows {
                iconFile.set(project.file("src/main/resources/icons/equinox.ico"))
                menuGroup = "Equinox"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "8d3e4c9a-5b72-4f19-a6d8-31c9e2b40751"
            }
        }
    }
}
