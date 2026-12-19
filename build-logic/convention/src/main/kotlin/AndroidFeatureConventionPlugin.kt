import com.amanjham.retailbanking.buildlogic.lib
import com.amanjham.retailbanking.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/**
 * A feature module: Compose UI, Hilt ViewModels and navigation, built on the core modules.
 * Features never depend on each other or on the data layer, only on domain interfaces.
 */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("retailbanking.android.library")
        pluginManager.apply("retailbanking.android.compose")
        pluginManager.apply("retailbanking.hilt")
        pluginManager.apply("org.jetbrains.kotlin.plugin.serialization")

        dependencies {
            add("implementation", project(":core:model"))
            add("implementation", project(":core:domain"))
            add("implementation", project(":core:designsystem"))
            add("implementation", project(":core:ui"))

            add("implementation", libs.lib("androidx.lifecycle.runtime.compose"))
            add("implementation", libs.lib("androidx.lifecycle.viewmodel.compose"))
            add("implementation", libs.lib("androidx.navigation.compose"))
            add("implementation", libs.lib("androidx.hilt.navigation.compose"))
            add("implementation", libs.lib("kotlinx.serialization.json"))

            add("testImplementation", project(":core:testing"))
        }
    }
}
