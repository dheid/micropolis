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
        // the GuiStrings bundles the texts come from, and the logic the composables only show
        implementation(project(":micropolis-presentation-client"))
        // the themes and the interface colors the scheme is built from
        implementation(project(":micropolis-foundation"))
        // the scheduler whose time a film sets itself, so that it does not depend on how long the
        // computer draws a frame (MapFilm, docs/LIBRARIES.md)
        implementation(libs.kotlinx.coroutines.test)
      }
    }
    jvmTest {
      // the app icon of the About dialog, which the window module ships (DialogShotsTest)
      resources.srcDir("../micropolis-presentation-window/src/main/resources")
      dependencies {
        implementation(libs.junit.jupiter.api)
        implementation(libs.assertj.core)
        implementation(libs.compose.ui.test)
        implementation(project(":micropolis-testing"))
        // the preference store kept in memory
        implementation(
          project.dependencies.testFixtures(project(":micropolis-presentation-client"))
        )
        // the city whose budget the form shows
        implementation(project(":micropolis-gameplay"))
        // jazzer-junit is not needed here; the engine and the launcher run the tests
        runtimeOnly(libs.junit.jupiter.engine)
        runtimeOnly(libs.junit.platform.launcher)
      }
    }
  }
}

// the measured line coverage, rounded down to one decimal (AGENTS.md section 12): 100 % before
// gameTitlePanel (#806) and aboutPanel/aboutDialog (#817), adapters that wire a ComposePanel, which
// needs a display (AGENTS.md 5.4a); the gate rises again with the tested composables that follow
coverageGate { minimumLineCoverage = "0.50".toBigDecimal() }
