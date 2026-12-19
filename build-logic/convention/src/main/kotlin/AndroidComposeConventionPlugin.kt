import com.amanjham.retailbanking.buildlogic.lib
import com.amanjham.retailbanking.buildlogic.libs
import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** Enables Compose in an app or library module and adds the Compose BOM. */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        val android = extensions.getByName("android") as CommonExtension<*, *, *, *, *, *>
        android.buildFeatures.compose = true

        dependencies {
            val bom = platform(libs.lib("compose.bom"))
            add("implementation", bom)
            add("implementation", libs.lib("compose.ui"))
            add("implementation", libs.lib("compose.material3"))
            add("implementation", libs.lib("compose.material.icons.extended"))
            add("implementation", libs.lib("compose.ui.tooling.preview"))
            add("debugImplementation", libs.lib("compose.ui.tooling"))
            add("debugImplementation", libs.lib("compose.ui.test.manifest"))
            add("testImplementation", bom)
            add("testImplementation", libs.lib("compose.ui.test.junit4"))
            // Compose UI tests also run for the release variant, which has no debug dependencies.
            add("testImplementation", libs.lib("compose.ui.test.manifest"))
            add("testImplementation", libs.lib("robolectric"))
            add("testImplementation", libs.lib("androidx.test.junit"))
        }
    }
}
