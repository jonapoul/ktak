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

// include(":ktak-compose-components")
// include(":ktak-compose-core")
// include(":ktak-compose-icons")
// include(":ktak-compose-navigation")
// include(":ktak-compose-preview")
 include(":ktak-core")
// include(":ktak-dagger")
// include(":ktak-plugin")
// include(":ktak-poolingcontainer")
// include(":ktak-res")
// include(":ktak-ui")

enableFeaturePreview("STABLE_CONFIGURATION_CACHE")
