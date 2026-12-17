plugins { id("micropolis.kotlin-compose") }

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        implementation(libs.compose.runtime)
        implementation(libs.compose.foundation)
        implementation(libs.compose.material3)
      }
    }
  }
}
