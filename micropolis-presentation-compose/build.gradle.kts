plugins {
  id("micropolis.kotlin-compose")
  id("micropolis.test-tasks")
  id("micropolis.kotlin-coverage")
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
    jvmMain {
      dependencies {
        // the GuiStrings bundles the texts come from; the composables need them at run time only
        runtimeOnly(project(":micropolis-presentation-client"))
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

// the measured line coverage, rounded down to one decimal (AGENTS.md section 12)
coverageGate { minimumLineCoverage = "1.00".toBigDecimal() }
