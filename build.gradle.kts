// Root build file: declares plugin versions once; modules apply them.
// AGP 9 provides built-in Kotlin support for Android modules, so the
// org.jetbrains.kotlin.android plugin is intentionally not used. Declaring
// kotlin-jvm here pins the Kotlin Gradle Plugin version used by AGP.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.room) apply false
}
