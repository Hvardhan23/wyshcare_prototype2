plugins {
    alias(libs.plugins.wyshcare.jvm.library)
}

// Pure Kotlin: no Android dependencies allowed in this module.
dependencies {
    api(project(":core:model"))
    api(libs.kotlinx.coroutines.core)
    implementation(libs.javax.inject)

    testImplementation(project(":core:testing"))
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
