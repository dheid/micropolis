package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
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

    onNodeWithText("Cash Flow").assertIsOn()
  }

  @Test
  fun showsCrimeAsOffAtFirst() = runComposeUiTest {
    show()

    onNodeWithText("Crime").assertIsOff()
  }

  @Test
  fun switchesACurveOnWhenItsButtonIsClicked() = runComposeUiTest {
    show()

    onNodeWithText("Crime").performClick()

    assertThat(board.view().selected()).contains(GraphData.CRIME)
  }

  @Test
  fun showsTheNewStateOfAButton() = runComposeUiTest {
    show()

    onNodeWithText("Crime").performClick()

    onNodeWithText("Crime").assertIsOn()
  }

  @Test
  fun followsTheBoardWhenTheCurvesChangeElsewhere() = runComposeUiTest {
    show()

    board.toggle(GraphData.MONEY)
    waitForIdle()

    onNodeWithText("Cash Flow").assertIsOff()
  }
}
