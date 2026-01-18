package ktak.convention

import com.android.build.api.dsl.CommonExtension
import ktak.gradle.libs
import ktak.gradle.withAnyId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.get
import org.jetbrains.compose.ComposePlugin
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradleSubplugin
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType.androidJvm

class ConventionCompose : Plugin<Project> {
  override fun apply(target: Project): Unit = with(target) {
    with(pluginManager) {
      apply(ConventionKotlin::class)
      apply(ComposeCompilerGradleSubplugin::class)
      apply(ComposePlugin::class)
    }

    pluginManager.withPlugin("com.android.base") {
      extensions.configure(CommonExtension::class) {
        buildFeatures.compose = true
      }
    }

    extensions.configure<ComposeCompilerGradlePluginExtension> {
      val metricReportDir = project.layout.buildDirectory.dir("compose_metrics")
      metricsDestination.set(metricReportDir)
      reportsDestination.set(metricReportDir)

      @Suppress("UnstableApiUsage")
      stabilityConfigurationFiles.add(rootProject.isolated.projectDirectory.file("config/compose-stability.conf"))

      targetKotlinPlatforms.addAll(androidJvm)
    }

    dependencies {
      "implementation"(platform(libs["compose.bom"]))
    }

    plugins.withAnyId("com.android.lint", "com.android.base") {
      dependencies {
        "lintChecks"(libs["compose.lint"])
      }
    }
  }
}
