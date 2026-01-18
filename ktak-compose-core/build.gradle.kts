plugins {
  id("ktak.module.compose")
}

dependencies {
  api(libs.androidx.lifecycle.viewmodel)
  api(libs.compose.material3)
  api(libs.compose.runtime)
  api(libs.compose.ui)
  api(libs.compose.uiGraphics)
  api(project(":ktak-core"))
  api(project(":ktak-plugin"))

  implementation(libs.androidx.annotation)
  implementation(libs.androidx.lifecycle.viewmodelCompose)
  implementation(libs.compose.foundation)
  implementation(libs.compose.foundationLayout)
  implementation(libs.compose.runtimeAnnotation)
  implementation(libs.compose.uiText)
  implementation(libs.compose.uiToolingPreview)
  implementation(libs.compose.uiUnit)
  implementation(libs.kotlinx.coroutines)
  implementation(libs.kotlinx.immutable)
  implementation(project(":ktak-res"))
}
