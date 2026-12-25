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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 300
private const val HEIGHT = 150
private const val COLUMNS = 12
private const val LEFT = 20
private const val CHART = "chart"
private const val SMOOTHING = 0.1f

@OptIn(ExperimentalTestApi::class)
class HighscoreChartDrawingTest {
  @Test
  fun showsTheBestAlsoWhereItRunsAlongTheResult() {
    val course = listOf(0, 50, 100)

    assertThat(columnColors(course, course)).anyMatch { it.isNearly(Color.Blue) }
  }

  /** The edges of a thin line are smoothed differently on each system. */
  private fun Color.isNearly(other: Color): Boolean =
    abs(red - other.red) < SMOOTHING && abs(blue - other.blue) < SMOOTHING && alpha > 1 - SMOOTHING

  /** The colors of some columns in the middle of the chart. */
  private fun columnColors(own: List<Int>, best: List<Int>): List<Color> {
    val state = HighscoreChartState("", own, best, "", "", "", emptyList())
    var colors = emptyList<Color>()
    runComposeUiTest {
      setContent {
        CompositionLocalProvider(LocalDensity provides Density(1f)) {
          Canvas(Modifier.size(WIDTH.dp, HEIGHT.dp).testTag(CHART)) {
            drawCourses(state, ChartColors(Color.Red, Color.Blue, Color.Gray))
          }
        }
      }
      val pixels = onNodeWithTag(CHART).captureToImage().toPixelMap()
      // every dash of a dashed line is met by one of these columns
      colors = (LEFT until LEFT + COLUMNS).flatMap { x -> (0 until HEIGHT).map { pixels[x, it] } }
    }
    return colors
  }
}
