import com.wyshcare.mobile.buildlogic.libs
import com.wyshcare.mobile.buildlogic.library
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/**
 * Feature module: Compose UI + ViewModels + Hilt.
 *
 * Features may depend on core:domain, core:model, core:ui and core:designsystem only. They never
 * depend on core:data, core:database, core:ble or on other feature modules.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("wyshcare.android.library.compose")
        pluginManager.apply("wyshcare.android.hilt")

        dependencies {
            add("implementation", project(":core:model"))
            add("implementation", project(":core:domain"))
            add("implementation", project(":core:ui"))
            add("implementation", project(":core:designsystem"))

            add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
            add("implementation", libs.library("androidx-lifecycle-viewmodel-compose"))
            add("implementation", libs.library("androidx-hilt-lifecycle-viewmodel-compose"))
            add("implementation", libs.library("androidx-navigation-compose"))
            add("implementation", libs.library("timber"))

            add("testImplementation", project(":core:testing"))
            add("testImplementation", libs.library("kotlinx-coroutines-test"))
            add("testImplementation", libs.library("turbine"))
            add("testImplementation", libs.library("robolectric"))
            add("testImplementation", libs.library("androidx-test-core"))
            add("testImplementation", libs.library("androidx-compose-ui-test-junit4"))
        }
    }
}
