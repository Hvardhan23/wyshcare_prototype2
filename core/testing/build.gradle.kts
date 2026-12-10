plugins {
    alias(libs.plugins.wyshcare.jvm.library)
}

// Shared test utilities: coroutine test rule and in-memory fakes of domain repositories.
// Only ever used as a testImplementation dependency.
dependencies {
    api(project(":core:domain"))
    api(libs.junit4)
    api(libs.kotlinx.coroutines.test)
}
