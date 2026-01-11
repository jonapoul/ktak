package ktak.convention

import app.cash.licensee.LicenseeExtension
import app.cash.licensee.LicenseePlugin
import app.cash.licensee.UnusedAction.IGNORE
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

class ConventionLicensee : Plugin<Project> {
  override fun apply(target: Project) = with(target) {
    pluginManager.apply(LicenseePlugin::class)

    extensions.configure<LicenseeExtension> {
      allow("Apache-2.0")
      unusedAction(IGNORE)
    }
  }
}
