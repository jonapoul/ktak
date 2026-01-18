package ktak.module

import com.autonomousapps.DependencyAnalysisPlugin
import ktak.convention.ConventionAndroid
import ktak.convention.ConventionAtak
import ktak.convention.ConventionDetekt
import ktak.convention.ConventionKotlin
import ktak.convention.ConventionLicensee
import ktak.convention.ConventionPublish
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.plugins.ide.idea.IdeaPlugin
import org.gradle.plugins.ide.idea.model.IdeaModel
import takdevx.dependencyguard.TakDependencyGuardExtension
import takdevx.dependencyguard.TakDependencyGuardPlugin

class ModuleAndroid : Plugin<Project> {
  override fun apply(target: Project): Unit = with(target) {
    with(pluginManager) {
      apply(ConventionKotlin::class)
      apply(ConventionAndroid::class)
      apply(ConventionAtak::class)
      apply(ConventionDetekt::class)
      apply(ConventionLicensee::class)
      apply(ConventionPublish::class)
      apply(IdeaPlugin::class)
      apply(DependencyAnalysisPlugin::class)
      apply(TakDependencyGuardPlugin::class)
    }

    extensions.configure<IdeaModel> {
      module {
        isDownloadJavadoc = true
        isDownloadSources = true
      }
    }

    extensions.configure(TakDependencyGuardExtension::class) {
      configuration("releaseCompileClasspath")
      configuration("releaseRuntimeClasspath")

      allow("androidx.activity:activity:1.8.2") // Should be 1.8.1
      allow("androidx.collection:collection-jvm:1.5.0") // Should be 1.4.5
      allow("androidx.collection:collection:1.5.0") // Should be 1.4.5
    }
  }
}
