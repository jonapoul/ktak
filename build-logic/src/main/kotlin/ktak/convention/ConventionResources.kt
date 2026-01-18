package ktak.convention

import com.android.build.api.dsl.LibraryExtension
import com.android.build.gradle.LibraryPlugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

class ConventionResources : Plugin<Project> {
  override fun apply(target: Project): Unit = with(target) {
    with(pluginManager) {
      apply(LibraryPlugin::class)
    }

    extensions.configure(LibraryExtension::class) {
      buildFeatures.resValues = true
      androidResources.enable = true
    }
  }
}
