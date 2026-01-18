plugins {
  alias(libs.plugins.abiValidator) apply false
  alias(libs.plugins.agp) apply false
  alias(libs.plugins.androidCacheFix) apply false
  alias(libs.plugins.compose) apply false
  alias(libs.plugins.dependencyGuardTak) apply false
  alias(libs.plugins.detekt) apply false
  alias(libs.plugins.dokka) apply false
  alias(libs.plugins.kotlin.android) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.licensee) apply false
  alias(libs.plugins.publish) apply false

  alias(libs.plugins.dependencyGuard)
  alias(libs.plugins.dependencyAnalysis)
}

dependencyGuard {
  configuration("classpath")
}

dependencyAnalysis {
  issues {
    all {
      onAny { severity("fail") }
      onDuplicateClassWarnings { severity("ignore") } // these come from ATAK SDK JAR
    }
  }
}
