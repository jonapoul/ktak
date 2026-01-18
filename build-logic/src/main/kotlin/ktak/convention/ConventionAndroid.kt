package ktak.convention

import com.android.build.api.dsl.LibraryExtension
import com.android.build.gradle.LibraryPlugin
import ktak.gradle.intProperty
import ktak.gradle.javaVersion
import org.gradle.android.AndroidCacheFixPlugin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

class ConventionAndroid : Plugin<Project> {
  override fun apply(target: Project): Unit = with(target) {
    with(pluginManager) {
      apply(LibraryPlugin::class)
      apply(AndroidCacheFixPlugin::class)
    }

    extensions.configure(LibraryExtension::class) {
      compileSdk = intProperty("ktak.compileSdk").get()

      defaultConfig {
        // e.g. ":ktak-compose-core" -> "ktak.compose.core"
        namespace = path
          .split(":", "-")
          .filter { it.isNotBlank() }
          .joinToString(separator = ".")
        minSdk = intProperty("ktak.minSdk").get()
        testInstrumentationRunnerArguments["disableAnalytics"] = "true"
        multiDexEnabled = false
      }

      val javaVersion = javaVersion()
      compileOptions {
        sourceCompatibility = javaVersion.get()
        targetCompatibility = javaVersion.get()
      }

      androidResources {
        enable = false
      }

      buildFeatures {
        aidl = false
        buildConfig = false
        compose = false
        dataBinding = false
        mlModelBinding = false
        prefab = false
        prefabPublishing = false
        renderScript = false
        resValues = false
        shaders = false
        viewBinding = false
      }

      lint {
        abortOnError = true
        checkGeneratedSources = false
        checkReleaseBuilds = false
        checkReleaseBuilds = false
        checkTestSources = true
        explainIssues = true
        htmlReport = true
        xmlReport = true

        @Suppress("UnstableApiUsage")
        lintConfig = project.rootProject
          .isolated
          .projectDirectory
          .file("config/lint.xml")
          .asFile
      }

      buildTypes.configureEach {
        // If you enable these with Kover in the same module, you'll get jacoco being loaded twice.
        // See https://github.com/Kotlin/kotlinx-kover/issues/739
        enableUnitTestCoverage = false
        enableAndroidTestCoverage = false
      }

      testOptions {
        unitTests {
          isIncludeAndroidResources = true
          isReturnDefaultValues = true
        }
      }
    }
  }
}
