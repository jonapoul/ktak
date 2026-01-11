plugins {
  id("ktak.module.compose")
  id("ktak.convention.resources")
}

dependencies {
  api(libs.compose.runtime)
  api(libs.compose.ui)

  implementation(project(":ktak-core"))
  implementation(project(":ktak-compose-core"))
  implementation(libs.compose.foundation)
  implementation(libs.compose.foundationLayout)
  implementation(libs.compose.material3)
  implementation(libs.compose.uiGraphics)
  implementation(libs.compose.uiToolingPreview)
}
