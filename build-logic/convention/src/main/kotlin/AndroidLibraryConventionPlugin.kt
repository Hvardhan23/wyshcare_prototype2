import com.android.build.api.dsl.LibraryExtension
import com.wyshcare.mobile.buildlogic.WyshCareSdk
import com.wyshcare.mobile.buildlogic.libs
import com.wyshcare.mobile.buildlogic.library
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Android library module (no Compose). */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")

        extensions.configure<LibraryExtension> {
            compileSdk {
                version = release(WyshCareSdk.compileSdk(target)) {
                    minorApiLevel = WyshCareSdk.compileSdkMinor(target)
                }
            }
            defaultConfig {
                minSdk = WyshCareSdk.minSdk(target)
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
            testOptions {
                unitTests.isIncludeAndroidResources = true
            }
        }

        dependencies {
            add("testImplementation", libs.library("junit4"))
        }
    }
}
