package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.graph.GraphData
import micropolisj.presentation.client.graph.TimePeriod
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class GraphScreenTest {
  private val board = seededBoard()

  private fun androidx.compose.ui.test.ComposeUiTest.show() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        GraphScreen(board, InterfaceTheme.LIGHT)
      }
    }
  }

  @Test
  fun marksTheShortRangeAsSelected() = runComposeUiTest {
    show()

    onNodeWithText("10 Years").assertIsSelected()
  }

  @Test
  fun leavesTheLongRangeUnselectedAtFirst() = runComposeUiTest {
    show()

    onNodeWithText("120 Years").assertIsNotSelected()
  }

  @Test
  fun switchesToTheLongRange() = runComposeUiTest {
    show()

    onNodeWithText("120 Years").performClick()

    assertThat(board.view().period()).isEqualTo(TimePeriod.ONETWENTY_YEARS)
  }

  @Test
  fun marksTheNewRangeAsSelected() = runComposeUiTest {
    show()

    onNodeWithText("120 Years").performClick()

    onNodeWithText("120 Years").assertIsSelected()
  }

  @Test
  fun showsMoneyAsOnAtFirst() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Cash Flow").assertIsOn()
  }

  @Test
  fun showsCrimeAsOffAtFirst() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Crime").assertIsOff()
  }

  @Test
  fun switchesACurveOnWhenItsButtonIsClicked() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Crime").performClick()

    assertThat(board.view().selected()).contains(GraphData.CRIME)
  }

  @Test
  fun showsTheNewStateOfAButton() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Crime").performClick()

    onNodeWithContentDescription("Crime").assertIsOn()
  }

  @Test
  fun followsTheBoardWhenTheCurvesChangeElsewhere() = runComposeUiTest {
    show()

    board.toggle(GraphData.MONEY)
    waitForIdle()

    onNodeWithContentDescription("Cash Flow").assertIsOff()
  }
}
