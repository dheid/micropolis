package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.Random
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.event.MicropolisMessage
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.client.text.GuiStrings.STRINGS
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.presentation.compose.setContentInSidePanelSize
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class SidePanelMessagesFoldTest {
  private val city = City(Random(1))
  private val board = NotificationBoard(city.mapSource)
  private val messages = MessageLog().apply { append("Power lines are needed.") }

  private fun ComposeUiTest.show() = setContentInSidePanelSize {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      SidePanelScreen(
        SidePanelState(),
        MiniMapModel(city.mapSource, FakeViewport()),
        messages,
        ShownEvaluation(
          EvaluationModel(city.evaluation) { city.settings.options.gameLevel() },
          city.cityEvents,
        ),
        board,
      ) {
        InterfaceTheme.LIGHT
      }
    }
  }

  private fun ComposeUiTest.fire() = runOnIdle {
    board.cityMessage(MicropolisMessage.FIRE_REPORT, CityLocation(30, 24))
  }

  @Test
  fun theEvaluationTakesTheRoomOfFoldedMessages() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.messages").performClick()
    val messagesEnd = onNodeWithTag("fold.side.messages").getUnclippedBoundsInRoot().bottom
    val evaluationStart = onNodeWithTag("fold.side.evaluation").getUnclippedBoundsInRoot().top

    assertThat((evaluationStart - messagesEnd).value).isLessThan(4.dp.value)
  }

  @Test
  fun hasNoDividerWhileTheMessagesAreFolded() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.messages").performClick()

    onNodeWithTag("divider.side").assertDoesNotExist()
  }

  @Test
  fun aNotificationOpensTheMessagesAgain() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.messages").performClick()
    fire()

    onNodeWithTag("fold.side.messages")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Open"))
  }

  @Test
  fun aFurtherNotificationOpensTheMessagesAgain() = runComposeUiTest {
    show()
    fire()
    onNodeWithTag("fold.side.messages").performClick()
    fire()

    onNodeWithTag("fold.side.messages")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Open"))
  }

  @Test
  fun theHeadingsInTheEvaluationAreHeadings() = runComposeUiTest {
    show()

    onNodeWithText(STRINGS.getString("public-opinion"))
      .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
  }
}
