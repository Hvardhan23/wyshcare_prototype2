plugins {
    alias(libs.plugins.wyshcare.android.library.asProvider())
    alias(libs.plugins.wyshcare.android.hilt)
    alias(libs.plugins.room)
}

android {
    namespace = "com.wyshcare.mobile.core.database"
}

room {
    // Exported schemas are committed so every future migration can be tested.
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
