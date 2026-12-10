package com.wyshcare.mobile.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

/** The shared `libs` version catalog (gradle/libs.versions.toml). */
val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

fun VersionCatalog.library(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).orElseThrow { IllegalArgumentException("Unknown library alias '$alias' in libs.versions.toml") }

fun VersionCatalog.versionInt(alias: String): Int =
    findVersion(alias).orElseThrow { IllegalArgumentException("Unknown version alias '$alias' in libs.versions.toml") }
        .requiredVersion.toInt()

/** SDK levels, read once from the catalog so every module uses identical values. */
object WyshCareSdk {
    fun minSdk(project: Project) = project.libs.versionInt("android-minSdk")
    fun compileSdk(project: Project) = project.libs.versionInt("android-compileSdk")
    fun compileSdkMinor(project: Project) = project.libs.versionInt("android-compileSdkMinor")
    fun targetSdk(project: Project) = project.libs.versionInt("android-targetSdk")
}
