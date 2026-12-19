package micropolisj.presentation.compose.evaluation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.io.File
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.evaluation.CityProblem
import micropolisj.gameplay.evaluation.EvaluationView
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.dialog.SHOT_THEMES
import micropolisj.presentation.compose.dialog.writeRoots
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

// the evaluation names this many problems at a time
private const val SHOWN = 4

/**
 * Draws the evaluation with every worst problem in the width of the side panel, in the light and
 * the dark theme, as `evaluation-problems-*.png` in `build/reports/compose-shots/modes/`.
 */
@OptIn(ExperimentalTestApi::class)
class EvaluationShotsTest {
  private val city = City(Random(1))

  private fun shoot(problems: List<CityProblem>, theme: InterfaceTheme, name: String): List<File> {
    var files = listOf<File>()
    runComposeUiTest {
      val view =
        object : EvaluationView by city.evaluation {
          override fun getProblemOrder() = problems.toTypedArray()

          override fun getProblemVotes() = problems.associateWith { 40 - 5 * problems.indexOf(it) }

          override fun getCityYes() = 62

          override fun getCityNo() = 38
        }
      setContent {
        MicropolisTheme(theme) {
          CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
            Box(Modifier.width(300.dp)) {
              EvaluationScreen(EvaluationModel(view) { 1 }, city.cityEvents)
            }
          }
        }
      }
      files = writeRoots(name)
    }
    return files
  }

  @Test
  fun drawsEveryWorstProblem() {
    val files =
      CityProblem.entries.chunked(SHOWN).withIndex().flatMap { (index, problems) ->
        SHOT_THEMES.flatMap { theme ->
          shoot(problems, theme, "evaluation-problems-$index-${theme.name.lowercase(Locale.ROOT)}")
        }
      }

    assertThat(files).allSatisfy { assertThat(it).isNotEmpty() }
  }
}
