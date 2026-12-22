package micropolisj.presentation.compose.graph

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.gameplay.statistics.ChronicleEvent
import micropolisj.gameplay.statistics.History
import micropolisj.presentation.client.graph.TimePeriod
import org.junit.jupiter.api.Test

private const val BUTTON = "Marked Moments (2)"
private const val LIST = "graph-moments"

/** The open popup of the moments while the city or the range changes. */
@OptIn(ExperimentalTestApi::class)
class MomentPopupCityTest {
  @Test
  fun closesForAClassicCity() = runComposeUiTest {
    val board = twoMoments()
    showPane(board)
    onNodeWithText(BUTTON).performClick()

    runOnIdle { board.showCity(History(), seededEvents()) }

    onNodeWithTag(LIST).assertDoesNotExist()
  }

  @Test
  fun followsAnotherCity() = runComposeUiTest {
    val board = twoMoments()
    val history = seededHistory()
    history.chronicle.enter(ChronicleEvent.TORNADO, history.cityTime)
    showPane(board)
    onNodeWithText(BUTTON).performClick()

    runOnIdle { board.showCity(history, seededEvents()) { true } }

    onNodeWithText("Marked Moments (1)").assertExists()
  }

  @Test
  fun staysOpenInAnotherRange() = runComposeUiTest {
    val board = twoMoments()
    showPane(board)
    onNodeWithText(BUTTON).performClick()

    runOnIdle { board.setPeriod(TimePeriod.ONETWENTY_YEARS) }

    onNodeWithTag(LIST).assertExists()
  }
}
