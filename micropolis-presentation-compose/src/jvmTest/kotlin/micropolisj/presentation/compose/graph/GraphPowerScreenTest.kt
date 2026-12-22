package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.client.graph.GraphData
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val LABEL = "Power Use"

/** The power use curve of the graphs: its button, what a screen reader hears, its color. */
@OptIn(ExperimentalTestApi::class)
class GraphPowerScreenTest {
  private fun board(modern: Boolean): GraphBoard {
    val history = seededHistory()
    history.power[0] = 72
    history.power[119] = 40
    return GraphBoard(history, seededEvents()) { modern }
  }

  private fun ComposeUiTest.show(board: GraphBoard) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      GraphScreen(board, InterfaceTheme.LIGHT)
    }
  }

  @Test
  fun offersNoPowerButtonInTheClassicMode() = runComposeUiTest {
    show(board(modern = false))

    onNodeWithText(LABEL).assertDoesNotExist()
  }

  @Test
  fun offersThePowerButtonInTheModernMode() = runComposeUiTest {
    show(board(modern = true))

    onNodeWithText(LABEL).assertExists()
  }

  @Test
  fun readsTheStateOfThePowerButtonToAScreenReader() = runComposeUiTest {
    show(board(modern = true))

    onNodeWithText(LABEL).performClick()

    onNodeWithText(LABEL).assertIsOn()
  }

  @Test
  fun makesThePowerButtonACheckBox() = runComposeUiTest {
    show(board(modern = true))

    onNodeWithText(LABEL)
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
  }

  @Test
  fun saysTheNewestPowerUseAsAPercentage() = runComposeUiTest {
    val board = board(modern = true)
    board.toggle(GraphData.POWER)
    show(board)

    onNodeWithContentDescription("Power Use: 72%, Rising", substring = true).assertExists()
  }

  private fun contrast(first: Color, second: Color): Float {
    val lighter = maxOf(first.luminance(), second.luminance())
    val darker = minOf(first.luminance(), second.luminance())
    return (lighter + 0.05f) / (darker + 0.05f)
  }

  @Test
  fun drawsThePowerCurveWithEnoughContrastInEveryTheme() {
    val ratios =
      InterfaceTheme.entries.map {
        val colors = GraphColors.forTheme(it)
        contrast(colors.curves.getValue(GraphData.POWER), colors.background)
      }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3f) }
  }
}
