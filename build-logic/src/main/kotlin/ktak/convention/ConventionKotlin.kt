package ktak.convention

import ktak.gradle.jvmTarget
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.HasConfigurableKotlinCompilerOptions
import org.jetbrains.kotlin.gradle.dsl.KotlinBaseExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinAndroidPluginWrapper
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

class ConventionKotlin : Plugin<Project> {
  override fun apply(target: Project): Unit = with(target) {
    with(plugins) {
      apply(KotlinAndroidPluginWrapper::class)
    }

    extensions.configure(HasConfigurableKotlinCompilerOptions::class) {
      compilerOptions {
        allWarningsAsErrors.set(true)
        freeCompilerArgs.addAll(FREE_COMPILER_ARGS)
      }
    }

    val compileTasks = tasks.withType(KotlinCompile::class)
    compileTasks.configureEach {
      compilerOptions { jvmTarget.set(jvmTarget()) }
    }

    tasks.register("compileAll") { dependsOn(compileTasks) }

    extensions.configure<KotlinBaseExtension> {
      explicitApi()
    }
  }

  private companion object {
    val FREE_COMPILER_ARGS = listOf(
      "-Xcontext-parameters", // https://kotlinlang.org/docs/whatsnew22.html#preview-of-context-parameters
      "-Xexplicit-api=strict",
      "-Xnested-type-aliases", // https://kotlinlang.org/docs/whatsnew22.html#support-for-nested-type-aliases
      "-opt-in=kotlin.RequiresOptIn",
    )
  }
}
