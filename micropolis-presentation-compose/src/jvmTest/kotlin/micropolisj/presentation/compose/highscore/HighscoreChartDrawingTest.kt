package micropolisj.presentation.compose.highscore

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 300
private const val HEIGHT = 150
private const val COLUMNS = 12
private const val CHART = "chart"
private const val SMOOTHING = 0.1f

@OptIn(ExperimentalTestApi::class)
class HighscoreChartDrawingTest {
  @Test
  fun showsTheBestAlsoWhereItRunsAlongTheResult() {
    val course = listOf(0, 50, 100)

    assertThat(columnColors(course, course) { 20 }).anyMatch { it.isNearly(Color.Blue) }
  }

  @Test
  fun hidesNoPieceOfTheResultBehindTheNameOfAShorterBest() {
    // just right of the second of five years, where the best ends
    val colors =
      columnColors(listOf(10, 95, 95, 95, 40), listOf(100, 100)) { gutter ->
        (WIDTH - gutter) / 4 + COLUMNS
      }

    assertThat(colors).anyMatch { it.isNearly(Color.Red) }
  }

  /** The edges of a thin line are smoothed differently on each system. */
  private fun Color.isNearly(other: Color): Boolean =
    abs(red - other.red) < SMOOTHING && abs(blue - other.blue) < SMOOTHING && alpha > 1 - SMOOTHING

  /** The colors of some columns of the chart, from the one that [left] chooses on. */
  private fun columnColors(own: List<Int>, best: List<Int>, left: (Int) -> Int): List<Color> {
    val state = HighscoreChartState("", own, best, "", "", "", "", "", emptyList())
    var x = 0
    var colors = emptyList<Color>()
    runComposeUiTest {
      setContent {
        val density = Density(1f)
        CompositionLocalProvider(LocalDensity provides density) {
          val measurer = rememberTextMeasurer()
          val labels =
            ChartLabels(
              measurer.measure("Own"),
              measurer.measure("Best"),
              measurer.measure("100"),
            )
          x = left(labels.gutter(density).toInt())
          Canvas(Modifier.size(WIDTH.dp, HEIGHT.dp).testTag(CHART)) {
            drawCourses(state, labels, ChartColors(Color.Red, Color.Blue, Color.Gray))
          }
        }
      }
      val pixels = onNodeWithTag(CHART).captureToImage().toPixelMap()
      // every dash of a dashed line is met by one of these columns
      colors =
        (x until x + COLUMNS).flatMap { column -> (0 until HEIGHT).map { pixels[column, it] } }
    }
    return colors
  }
}
