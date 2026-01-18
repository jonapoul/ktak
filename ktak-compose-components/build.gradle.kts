plugins {
  id("ktak.module.compose")
}

dependencies {
  api(libs.compose.foundation)
  api(libs.compose.foundationLayout)
  api(libs.compose.runtime)
  api(libs.compose.material3)
  api(libs.compose.ui)
  api(libs.compose.uiGraphics)
  api(libs.compose.uiText)

  implementation(libs.compose.animation)
  implementation(libs.compose.materialIcons)
  implementation(libs.compose.materialIconsExtended)
  implementation(libs.compose.runtimeAnnotation)
  implementation(libs.compose.uiGeometry)
  implementation(libs.compose.uiToolingPreview)
  implementation(libs.compose.uiUnit)
  implementation(libs.compose.uiUtil)
  implementation(libs.kotlinx.coroutines)
  implementation(libs.kotlinx.immutable)
  implementation(project(":ktak-compose-core"))
  implementation(project(":ktak-compose-icons"))

  compileOnly(project(":ktak-compose-preview"))
}
