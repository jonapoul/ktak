package ktak.module

import ktak.convention.ConventionCompose
import ktak.gradle.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.get

class ModuleCompose : Plugin<Project> {
  override fun apply(target: Project): Unit = with(target) {
    with(pluginManager) {
      apply(ModuleAndroid::class)
      apply(ConventionCompose::class)
    }

    dependencies {
      "debugRuntimeOnly"(libs["compose.uiTooling"])
    }
  }
}
