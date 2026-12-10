plugins {
    alias(libs.plugins.wyshcare.android.library.compose)
}

android {
    namespace = "com.wyshcare.mobile.core.ui"
}

// Health-domain-aware UI shared by feature modules: vital labels, icons, value formatting,
// and reading components that always show the reading's source.
dependencies {
    api(project(":core:designsystem"))
    api(project(":core:model"))

    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.compose.ui.test.junit4)
}
