package ktak.convention

import com.vanniktech.maven.publish.MavenPublishPlugin
import kotlinx.validation.BinaryCompatibilityValidatorPlugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.jetbrains.dokka.gradle.DokkaExtension
import org.jetbrains.dokka.gradle.DokkaPlugin
import org.jetbrains.dokka.gradle.engine.parameters.VisibilityModifier.Public

class ConventionPublish : Plugin<Project> {
  override fun apply(target: Project): Unit = with(target) {
    with(pluginManager) {
      apply(MavenPublishPlugin::class)
      apply(DokkaPlugin::class)
      apply(BinaryCompatibilityValidatorPlugin::class)
    }

    extensions.configure<DokkaExtension> {
      moduleName.set(project.path)

      dokkaPublications.configureEach {
        failOnWarning.set(true)
        suppressInheritedMembers.set(true)
        suppressObviousFunctions.set(true)
      }

      dokkaSourceSets.configureEach {
        documentedVisibilities.add(Public)
        reportUndocumented.set(true)
        skipDeprecated.set(true)
        suppressGeneratedFiles.set(true)

        perPackageOption {
          matchingRegex.set(".*\\.internal.*")
          suppress.set(true)
        }

        sourceLink {
          localDirectory.set(layout.projectDirectory.dir("src"))
          remoteLineSuffix.set("#L")
          val path = project.path.replace(":", "")
          remoteUrl(providers.gradleProperty("POM_SCM_URL").map { "$it/tree/main/$path/src" })
        }
      }
    }
  }
}
