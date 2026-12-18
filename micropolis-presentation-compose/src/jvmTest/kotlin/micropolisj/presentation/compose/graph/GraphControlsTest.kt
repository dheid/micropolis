package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.graph.GraphData
import micropolisj.presentation.client.graph.TimePeriod
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The keys of the range and the names beside the curve buttons. */
@OptIn(ExperimentalTestApi::class)
class GraphControlsTest {
  private val board = seededBoard()

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      GraphScreen(board, InterfaceTheme.LIGHT)
    }
  }

  private fun ComposeUiTest.press(range: String, key: Key) {
    onNodeWithText(range).requestFocus()
    onNodeWithText(range).performKeyInput { pressKey(key) }
    waitForIdle()
  }

  @Test
  fun choosesTheNextRangeWithTheRightArrow() = runComposeUiTest {
    show()

    press("10 Years", Key.DirectionRight)

    assertThat(board.view().period()).isEqualTo(TimePeriod.ONETWENTY_YEARS)
  }

  @Test
  fun movesTheFocusWithTheChoice() = runComposeUiTest {
    show()

    press("10 Years", Key.DirectionRight)

    onNodeWithText("120 Years").assertIsFocused()
  }

  @Test
  fun choosesThePreviousRangeWithTheLeftArrow() = runComposeUiTest {
    show()
    onNodeWithText("120 Years").performClick()

    press("120 Years", Key.DirectionLeft)

    assertThat(board.view().period()).isEqualTo(TimePeriod.TEN_YEARS)
  }

  @Test
  fun togglesACurveByItsName() = runComposeUiTest {
    show()

    onNodeWithText("Crime").performClick()

    assertThat(board.view().selected()).contains(GraphData.CRIME)
  }
}
