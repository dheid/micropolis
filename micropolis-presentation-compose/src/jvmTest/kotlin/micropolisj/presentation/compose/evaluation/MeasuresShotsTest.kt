package micropolisj.presentation.compose.evaluation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.evaluation.CityMeasure
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.dialog.SHOT_THEMES
import micropolisj.presentation.compose.dialog.writeRoots
import micropolisj.presentation.compose.sidepanel.SIDE_PANEL_WIDTH
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val DIALOG_WIDTH = 420

/**
 * Draws the evaluation with no and with three chosen measures, also at twice the interface size,
 * and the dialog of the choice with a refused fourth, as `measures-*.png` in
 * `build/reports/compose-shots/modes/`.
 */
@OptIn(ExperimentalTestApi::class)
class MeasuresShotsTest {
  private val harness = MeasuresHarness()

  private fun chooseThree() {
    harness.chosen.choose(CityMeasure.CRIME)
    harness.chosen.choose(CityMeasure.TRAFFIC)
    harness.chosen.choose(CityMeasure.LAND_VALUE)
  }

  private fun passTwoYears() {
    harness.aYearLater(crimeThen = 30, trafficThen = 40)
    harness.aYearLater(crimeThen = 45, trafficThen = 25)
  }

  @Composable
  private fun Panel(theme: InterfaceTheme, zoom: Float, measures: ShownMeasures?) =
    InterfaceScale(zoom) {
      MicropolisTheme(theme) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          Box(
            Modifier.width(SIDE_PANEL_WIDTH.dp)
              .background(MaterialTheme.colorScheme.surfaceContainerLowest)
              .padding(8.dp)
          ) {
            EvaluationScreen(
              EvaluationModel(harness.city.evaluation) { 1 },
              harness.city.cityEvents,
              measures,
            )
          }
        }
      }
    }

  private fun shoot(name: String, zoom: Float, measures: ShownMeasures?): List<File> {
    var files = listOf<File>()
    for (theme in SHOT_THEMES) {
      runComposeUiTest {
        setContent { Panel(theme, zoom, measures) }
        files = files + writeRoots("measures-$name-${theme.name.lowercase(Locale.ROOT)}")
      }
    }
    return files
  }

  private fun shootDialog(): List<File> {
    var files = listOf<File>()
    for (theme in SHOT_THEMES) {
      runComposeUiTest {
        setContent {
          MicropolisTheme(theme) {
            CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
              Box(Modifier.width(DIALOG_WIDTH.dp).background(MaterialTheme.colorScheme.surface)) {
                MeasureChoiceContent(harness.section) {}
              }
            }
          }
        }
        measureBox("Pollution").performClick()
        files = files + writeRoots("measures-dialog-${theme.name.lowercase(Locale.ROOT)}")
      }
    }
    return files
  }

  @Test
  fun drawsTheMeasures() {
    val before = shoot("before", 1f, null)
    val nothing = shoot("nothing", 1f, ShownMeasures(harness.section) {})
    chooseThree()
    val untried = shoot("no-trend", 1f, ShownMeasures(harness.section) {})
    passTwoYears()
    val three = shoot("three", 1f, ShownMeasures(harness.section) {})
    val large = shoot("three-200", 2f, ShownMeasures(harness.section) {})

    assertThat(before + nothing + untried + three + large + shootDialog()).allSatisfy {
      assertThat(it).isNotEmpty()
    }
  }
}
