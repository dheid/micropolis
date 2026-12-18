package micropolisj.presentation.compose.sidepanel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.minimap.MiniMapLayout
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.client.text.GuiStrings.STRINGS
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val ROOM = 1000
private const val PANEL_HEIGHT = 900

@OptIn(ExperimentalTestApi::class)
class SidePanelScreenTest {
  private val city = City(Random(1))
  private val state = SidePanelState()
  private val messages = MessageLog()
  private val board = NotificationBoard(city.mapSource)
  private val miniMap = MiniMapModel(city.mapSource, FakeViewport())
  private val evaluation =
    ShownEvaluation(
      EvaluationModel(city.evaluation) { city.settings.options.gameLevel() },
      city.cityEvents,
    )

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Box(Modifier.size(MiniMapLayout.WIDTH.dp, PANEL_HEIGHT.dp)) {
        SidePanelScreen(state, miniMap, messages, evaluation, board) { InterfaceTheme.LIGHT }
      }
    }
  }

  private val publicOpinion = STRINGS.getString("public-opinion")

  @Test
  fun showsTheEvaluation() = runComposeUiTest {
    show()

    onNodeWithText(publicOpinion).assertExists()
  }

  @Test
  fun foldsTheEvaluationAway() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.evaluation").performClick()

    onNodeWithText(publicOpinion).assertDoesNotExist()
  }

  @Test
  fun unfoldsTheEvaluationAgain() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.evaluation").performClick()
    onNodeWithTag("fold.side.evaluation").performClick()

    onNodeWithText(publicOpinion).assertExists()
  }

  @Test
  fun unfoldsTheEvaluationWhenAskedFor() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.evaluation").performClick()
    runOnIdle { state.showEvaluation() }

    onNodeWithText(publicOpinion).assertExists()
  }

  @Test
  fun foldsTheMiniMapAway() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.mini_map").performClick()

    onNodeWithText("All").assertDoesNotExist()
  }

  @Test
  fun showsTheMiniMapMenu() = runComposeUiTest {
    show()

    onNodeWithText("All").assertExists()
  }

  @Test
  fun showsAMessage() = runComposeUiTest {
    messages.append("Power lines are needed.")
    show()

    onNodeWithText("Power lines are needed.").assertExists()
  }

  @Test
  fun showsANotificationInsteadOfTheMessages() = runComposeUiTest {
    messages.append("Power lines are needed.")
    show()
    runOnIdle { board.cityMessage(MicropolisMessage.FIRE_REPORT, CityLocation(30, 24)) }

    onNodeWithText("Power lines are needed.").assertDoesNotExist()
  }

  @Test
  fun showsTheMessagesAgainWhenTheNotificationCloses() = runComposeUiTest {
    messages.append("Power lines are needed.")
    show()
    runOnIdle { board.cityMessage(MicropolisMessage.FIRE_REPORT, CityLocation(30, 24)) }
    runOnIdle { board.dismiss() }

    onNodeWithText("Power lines are needed.").assertExists()
  }

  @Test
  fun movesTheDividerWithTheArrowKeys() = runComposeUiTest {
    show()
    onNodeWithTag("divider.side").requestFocus()
    onNodeWithTag("divider.side").performKeyInput { pressKey(Key.DirectionDown) }

    assertThat(state.messagesHeight(ROOM)).isGreaterThan(SidePanelState.MESSAGES_HEIGHT)
  }
}
