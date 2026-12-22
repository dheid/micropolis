package micropolisj.presentation.compose.sidepanel

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.client.notification.NotificationBoard
import micropolisj.presentation.client.notification.PlaceShower
import micropolisj.presentation.client.sidepanel.SidePanelState
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.minimap.FakeViewport
import micropolisj.presentation.compose.setContentInSidePanelSize
import org.junit.jupiter.api.Test

private const val MESSAGE = "Power lines are needed."

@OptIn(ExperimentalTestApi::class)
class SectionHeaderTest {
  private val city = City(Random(1))
  private val state = SidePanelState()
  private val messages = MessageLog().apply { append(MESSAGE) }
  private val board = NotificationBoard(city.mapSource, { false }) { GameMode.CLASSIC }

  private fun ComposeUiTest.show() = setContentInSidePanelSize {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      SidePanelScreen(
        state,
        MiniMapModel(city.mapSource, FakeViewport()),
        messages,
        ShownCity(
          EvaluationModel(city.evaluation) { city.settings.options.gameLevel() },
          city.cityEvents,
        ),
        PlaceShower(MiniMapModel(city.mapSource, FakeViewport())),
      )
    }
  }

  private val isHeading = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)

  private fun isInState(state: String) =
    SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state)

  @Test
  fun theMiniMapHasAHeading() = runComposeUiTest {
    show()

    onNodeWithTag("fold.side.mini_map").assert(isHeading)
  }

  @Test
  fun theMessagesHaveAHeading() = runComposeUiTest {
    show()

    onNodeWithTag("fold.side.messages").assert(isHeading)
  }

  @Test
  fun theEvaluationHasAHeading() = runComposeUiTest {
    show()

    onNodeWithTag("fold.side.evaluation").assert(isHeading)
  }

  @Test
  fun saysThatAPartIsOpen() = runComposeUiTest {
    show()

    onNodeWithTag("fold.side.messages").assert(isInState("Open"))
  }

  @Test
  fun saysThatAPartIsFolded() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.messages").performClick()

    onNodeWithTag("fold.side.messages").assert(isInState("Folded"))
  }

  // Compose Desktop hands no state description to screen readers, so the name says it too
  @Test
  fun namesThePartWithItsState() = runComposeUiTest {
    show()

    onNodeWithTag("fold.side.mini_map").assertContentDescriptionEquals("Mini Map, Open")
  }

  @Test
  fun foldsTheMessagesByClick() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.messages").performClick()

    onNodeWithText(MESSAGE).assertDoesNotExist()
  }

  @Test
  fun foldsByEnter() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.messages").requestFocus()
    onNodeWithTag("fold.side.messages").performKeyInput { pressKey(Key.Enter) }

    onNodeWithText(MESSAGE).assertDoesNotExist()
  }

  @Test
  fun foldsBySpace() = runComposeUiTest {
    show()
    onNodeWithTag("fold.side.messages").requestFocus()
    onNodeWithTag("fold.side.messages").performKeyInput { pressKey(Key.Spacebar) }

    onNodeWithText(MESSAGE).assertDoesNotExist()
  }
}
