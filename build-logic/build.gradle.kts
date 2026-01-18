import java.util.Properties

plugins {
  `kotlin-dsl`
}

val props = Properties().also { it.load(file("../gradle.properties").reader()) }
val javaInt = props["ktak.javaVersion"]?.toString()?.toInt() ?: error("Failed getting java version from $props")
val javaVersion = JavaVersion.toVersion(javaInt)

java {
  sourceCompatibility = javaVersion
  targetCompatibility = javaVersion
}

kotlin {
  jvmToolchain(javaInt)
}

tasks.validatePlugins {
  enableStricterValidation = true
  failOnWarning = true
}

dependencies {
  fun compileOnlyPlugin(plugin: Provider<PluginDependency>) =
    compileOnly(plugin.map { "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version.requiredVersion}" })

  compileOnlyPlugin(libs.plugins.abiValidator)
  compileOnlyPlugin(libs.plugins.agp)
  compileOnlyPlugin(libs.plugins.androidCacheFix)
  compileOnlyPlugin(libs.plugins.compose)
  compileOnlyPlugin(libs.plugins.dependencyAnalysis)
  compileOnlyPlugin(libs.plugins.dependencyGuardTak)
  compileOnlyPlugin(libs.plugins.detekt)
  compileOnlyPlugin(libs.plugins.dokka)
  compileOnlyPlugin(libs.plugins.kotlin.android)
  compileOnlyPlugin(libs.plugins.kotlin.compose)
  compileOnlyPlugin(libs.plugins.licensee)
  compileOnlyPlugin(libs.plugins.publish)
}

gradlePlugin {
  plugins {
    operator fun String.invoke(impl: String) = register(this) {
      id = this@invoke
      implementationClass = impl
    }

    "ktak.convention.resources"(impl = "ktak.convention.ConventionResources")
    "ktak.module.android"(impl = "ktak.module.ModuleAndroid")
    "ktak.module.compose"(impl = "ktak.module.ModuleCompose")
  }
}
