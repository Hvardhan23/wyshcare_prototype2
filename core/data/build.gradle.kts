plugins {
    alias(libs.plugins.wyshcare.android.library.asProvider())
    alias(libs.plugins.wyshcare.android.hilt)
}

android {
    namespace = "com.wyshcare.mobile.core.data"
}

dependencies {
    api(project(":core:domain"))
    implementation(project(":core:database"))
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.timber)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.androidx.room.runtime)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
