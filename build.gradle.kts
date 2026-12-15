/*
 * Equinox Desktop is currently in rolling Alpha (no semver releases yet).
 * jpackage requires an internal numeric packageVersion (0.1.0), while the app UI
 * and GitHub release use the "Alpha" channel + build date stamp.
 */
extra["equinoxDesktopPackageVersion"] = "0.1.0"
extra["equinoxDesktopBuildStamp"] = "2026.12.15"

plugins {
    id("org.jetbrains.kotlin.multiplatform") version "2.3.20" apply false
    id("org.jetbrains.kotlin.jvm") version "2.3.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.20" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "2.3.20" apply false
    id("org.jetbrains.compose") version "1.10.3" apply false
}
