package ktak.module

import com.autonomousapps.DependencyAnalysisPlugin
import com.dropbox.gradle.plugins.dependencyguard.DependencyGuardPlugin
import com.dropbox.gradle.plugins.dependencyguard.DependencyGuardPluginExtension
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
      apply(DependencyGuardPlugin::class)
    }

    extensions.configure<IdeaModel> {
      module {
        isDownloadJavadoc = true
        isDownloadSources = true
      }
    }

    extensions.configure(DependencyGuardPluginExtension::class) {
      configuration("releaseCompileClasspath")
      configuration("releaseRuntimeClasspath")
    }
  }
}
