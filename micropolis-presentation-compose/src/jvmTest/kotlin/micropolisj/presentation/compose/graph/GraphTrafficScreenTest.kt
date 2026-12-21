package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import java.io.File
import java.util.Locale
import java.util.Random
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.client.graph.GraphData
import micropolisj.presentation.client.graph.TimePeriod
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Test

private val SHOTS = File("build/reports/compose-shots")

/** The traffic curve of the graphs: its button only in the modern mode, and how it looks. */
@OptIn(ExperimentalTestApi::class)
class GraphTrafficScreenTest {
  private fun board(modern: Boolean): GraphBoard {
    val history = seededHistory()
    val random = Random(11)
    var value = 90
    for (position in history.traffic.indices.reversed()) {
      value = (value + random.nextInt(21) - 11).coerceIn(0, 255)
      history.traffic[position] = value
    }
    return GraphBoard(history, seededEvents()) { modern }
  }

  private fun ComposeUiTest.show(board: GraphBoard) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      GraphScreen(board, InterfaceTheme.LIGHT)
    }
  }

  @Test
  fun offersNoTrafficButtonInTheClassicMode() = runComposeUiTest {
    show(board(modern = false))

    onNodeWithText("Traffic").assertDoesNotExist()
  }

  @Test
  fun offersTheTrafficButtonInTheModernMode() = runComposeUiTest {
    show(board(modern = true))

    onNodeWithText("Traffic").assertExists()
  }

  @Test
  fun readsTheStateOfTheTrafficButtonToAScreenReader() = runComposeUiTest {
    show(board(modern = true))

    onNodeWithText("Traffic").performClick()

    onNodeWithText("Traffic").assertIsOn()
  }

  @Test
  fun makesTheTrafficButtonACheckBox() = runComposeUiTest {
    show(board(modern = true))

    onNodeWithText("Traffic")
      .assert(
        SemanticsMatcher.expectValue(
          androidx.compose.ui.semantics.SemanticsProperties.Role,
          Role.Checkbox,
        )
      )
  }

  private fun shoot(width: Int, name: String): ByteArray {
    val board = board(modern = true)
    board.toggle(GraphData.TRAFFIC)
    board.setPeriod(TimePeriod.TEN_YEARS)
    val scene =
      ImageComposeScene(width = width, height = 176, density = Density(1f)) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          InterfaceScale(1f) { GraphScreen(board, InterfaceTheme.LIGHT) }
        }
      }
    val png = checkNotNull(scene.render().encodeToData(EncodedImageFormat.PNG)).bytes
    scene.close()
    SHOTS.mkdirs()
    File(SHOTS, name).writeBytes(png)
    return png
  }

  @Test
  fun drawsTheTrafficCurveOfAModernCity() {
    assertThat(shoot(WINDOW_MINIMUM_WIDTH, "graphs-traffic-modern.png")).isNotEmpty()
  }

  @Test
  fun survivesAPlotNarrowerThanItsYearLabels() {
    assertThat(shoot(NARROW_WIDTH, "graphs-traffic-narrow.png")).isNotEmpty()
  }

  private companion object {
    // the narrowest game window
    const val WINDOW_MINIMUM_WIDTH = 640
    // the legend of three columns leaves the plot less than a year label
    const val NARROW_WIDTH = 330
  }
}
