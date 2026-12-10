plugins {
    alias(libs.plugins.wyshcare.android.library.asProvider())
}

android {
    namespace = "com.wyshcare.mobile.core.ble"
}

// BLE implementation starts in Phase 2. No module depends on core:ble yet.
dependencies {
    implementation(project(":core:model"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.timber)
}
