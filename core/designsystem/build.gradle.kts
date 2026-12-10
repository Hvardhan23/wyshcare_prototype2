plugins {
    alias(libs.plugins.wyshcare.android.library.compose)
}

android {
    namespace = "com.wyshcare.mobile.core.designsystem"
}

// Generic, domain-agnostic UI building blocks. Must not depend on any other project module.
dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    api(libs.androidx.compose.material3)

    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.compose.ui.test.junit4)
}
