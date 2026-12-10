import com.android.build.api.dsl.ApplicationExtension
import com.wyshcare.mobile.buildlogic.WyshCareSdk
import com.wyshcare.mobile.buildlogic.libs
import com.wyshcare.mobile.buildlogic.library
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Android application module with Jetpack Compose. */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")

        extensions.configure<ApplicationExtension> {
            compileSdk {
                version = release(WyshCareSdk.compileSdk(target)) {
                    minorApiLevel = WyshCareSdk.compileSdkMinor(target)
                }
            }
            defaultConfig {
                minSdk = WyshCareSdk.minSdk(target)
                targetSdk = WyshCareSdk.targetSdk(target)
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
            buildFeatures {
                compose = true
            }
            testOptions {
                unitTests.isIncludeAndroidResources = true
            }
        }

        dependencies {
            add("implementation", platform(libs.library("androidx-compose-bom")))
            add("testImplementation", platform(libs.library("androidx-compose-bom")))
            add("androidTestImplementation", platform(libs.library("androidx-compose-bom")))
            add("debugImplementation", libs.library("androidx-compose-ui-tooling"))
            add("debugImplementation", libs.library("androidx-compose-ui-test-manifest"))
            add("testImplementation", libs.library("junit4"))
        }
    }
}
