plugins {
  id("ktak.module.compose")
  id("ktak.convention.resources")
}

dependencies {
  api(libs.compose.runtime)
  api(libs.compose.ui)

  implementation(libs.compose.foundation)
  implementation(libs.compose.foundationLayout)
  implementation(libs.compose.material3)
  implementation(libs.compose.runtimeAnnotation)
  implementation(libs.compose.uiGeometry)
  implementation(libs.compose.uiGraphics)
  implementation(libs.compose.uiText)
  implementation(libs.compose.uiToolingPreview)
  implementation(libs.compose.uiUnit)
  implementation(libs.kotlinx.immutable)
  implementation(project(":ktak-compose-core"))

  compileOnly(project(":ktak-compose-preview"))
}
