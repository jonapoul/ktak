plugins {
  id("ktak.module.android")
  id("ktak.convention.resources")
}

dependencies {
  api(project(":ktak-core"))
  implementation(libs.kotlinx.coroutines)
}
