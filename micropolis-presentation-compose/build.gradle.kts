plugins {
  id("micropolis.kotlin-compose")
  id("micropolis.test-tasks")
  id("micropolis.formatting")
}

kotlin {
  sourceSets {
    commonMain {
      dependencies {
        implementation(libs.compose.runtime)
        implementation(libs.compose.foundation)
        implementation(libs.compose.material3)
      }
    }
    jvmTest {
      dependencies {
        implementation(libs.junit.jupiter.api)
        implementation(libs.assertj.core)
        implementation(libs.compose.ui.test)
        implementation(project(":micropolis-testing"))
        // jazzer-junit is not needed here; the engine and the launcher run the tests
        runtimeOnly(libs.junit.jupiter.engine)
        runtimeOnly(libs.junit.platform.launcher)
      }
    }
  }
}
