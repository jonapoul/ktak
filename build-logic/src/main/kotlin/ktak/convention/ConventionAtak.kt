package ktak.convention

import ktak.gradle.localProperties
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import java.io.File

class ConventionAtak : Plugin<Project> {
  override fun apply(target: Project): Unit = with(target) {
    val atakSdkJar = localProperties().map { props -> props["ktak.atakSdkJar"]?.let(::File) }
    dependencies {
      "compileOnly"(files(atakSdkJar.get()))
    }
  }
}
