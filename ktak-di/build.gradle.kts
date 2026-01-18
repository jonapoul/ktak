plugins {
  id("ktak.module.android")
}

dependencies {
  implementation(libs.javax.inject)
  compileOnly(project(":ktak-core"))
}
