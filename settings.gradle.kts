@file:Suppress("UnstableApiUsage")

rootProject.name = "ktak"

pluginManagement {
  repositories {
    gradlePluginPortal()
    mavenCentral()
    google()
  }
}

dependencyResolutionManagement {
  repositories {
    mavenCentral()
    google()
  }
}

includeBuild("build-logic")

include(":ktak-compose-components")
include(":ktak-compose-core")
include(":ktak-compose-icons")
include(":ktak-compose-navigation")
include(":ktak-compose-preview")
include(":ktak-core")
include(":ktak-di")
include(":ktak-plugin")
include(":ktak-poolingcontainer")
include(":ktak-res")
include(":ktak-ui")

plugins {
  id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
  id("com.gradle.develocity") version "4.3.1"
}

develocity.buildScan {
  if (!gradle.startParameter.isBuildScan) {
    publishing.onlyIf { it.isAuthenticated }
  }

  uploadInBackground = false
}

enableFeaturePreview("STABLE_CONFIGURATION_CACHE")
