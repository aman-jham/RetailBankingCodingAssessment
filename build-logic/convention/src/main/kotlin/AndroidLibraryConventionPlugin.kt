import com.amanjham.retailbanking.buildlogic.configureKotlinAndroid
import com.amanjham.retailbanking.buildlogic.lib
import com.amanjham.retailbanking.buildlogic.libs
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")
        pluginManager.apply("org.jetbrains.kotlin.android")
        extensions.configure<LibraryExtension> {
            configureKotlinAndroid(this)
            defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
        // Modules without device tests get no test APK, so `connectedDebugAndroidTest` only
        // runs where there is something to run.
        val hasAndroidTests = projectDir.resolve("src/androidTest").exists()
        extensions.configure<LibraryAndroidComponentsExtension> {
            beforeVariants { it.androidTest.enable = it.androidTest.enable && hasAndroidTests }
        }
        dependencies {
            add("testImplementation", libs.lib("junit"))
            add("testImplementation", libs.lib("kotlinx.coroutines.test"))
        }
    }
}
