plugins {
  id("ktak.module.compose")
}

dependencies {
  api(libs.androidx.lifecycle.viewmodel)
  api(libs.compose.runtime)
  api(project(":ktak-compose-core"))
  api(project(":ktak-core"))

  implementation(libs.androidx.annotation)
  implementation(libs.compose.runtimeAnnotation)
}
