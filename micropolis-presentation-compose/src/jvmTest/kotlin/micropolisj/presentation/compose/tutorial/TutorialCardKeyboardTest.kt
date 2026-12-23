package micropolisj.presentation.compose.tutorial

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.tutorial.EndReason
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val LONG_TEXT = "Build a road beside the zone, so that it can grow. ".repeat(40)

/** The card of the tutorial with the keyboard alone, and with more text than it has room for. */
@OptIn(ExperimentalTestApi::class)
class TutorialCardKeyboardTest {
  private val lesson = LessonFixture().start()
  private val map = FocusRequester()

  private fun ComposeUiTest.show(text: String? = null, height: Int = 600) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Box(Modifier.requiredSize(360.dp, height.dp)) {
        // stands in for the map, which the card gives the focus to
        Box(Modifier.size(1.dp).focusRequester(map).focusable().testTag("map"))
        TutorialCard(
          lesson.tutorial,
          { InterfaceTheme.LIGHT },
          lessonText = { text ?: it },
          onGoOn = { map.requestFocus() },
        )
      }
    }
  }

  private fun ComposeUiTest.focus(label: String) {
    onNodeWithText(label).performSemanticsAction(SemanticsActions.RequestFocus)
  }

  private fun ComposeUiTest.pressEnterOnTheFocused() {
    onNode(isFocused()).performKeyInput { pressKey(Key.Enter) }
    waitForIdle()
  }

  @Test
  fun followsTheWholeLessonWithEnterAlone() = runComposeUiTest {
    show()
    focus("Skip Step")

    repeat(3) { pressEnterOnTheFocused() }

    assertThat(lesson.tutorial.end.map { it.reason() }).contains(EndReason.FINISHED)
  }

  @Test
  fun keepsTheFocusOnTheButtonThatGoesOnOnceTheStepIsDone() = runComposeUiTest {
    show()
    focus("Skip Step")

    lesson.complete(1)

    onNodeWithText("Next").assertIsFocused()
  }

  @Test
  fun givesTheFocusToTheMapAfterNext() = runComposeUiTest {
    show()
    focus("Skip Step")
    lesson.complete(1)

    pressEnterOnTheFocused()

    onNodeWithTag("map").assertIsFocused()
  }

  @Test
  fun givesTheFocusToTheMapAfterAClickOnNext() = runComposeUiTest {
    show()
    lesson.complete(1)

    onNodeWithText("Next").performClick()
    waitForIdle()

    onNodeWithTag("map").assertIsFocused()
  }

  @Test
  fun keepsTheFocusOnNextWhenTheNextStepIsDoneAlready() = runComposeUiTest {
    show()
    focus("Skip Step")
    lesson.complete(2)
    lesson.complete(1)

    pressEnterOnTheFocused()

    onNodeWithText("Next").assertIsFocused()
  }

  @Test
  fun keepsTheFocusOnTheCardWhenThereIsNoWayBackAnyMore() = runComposeUiTest {
    show()
    focus("Skip Step")
    pressEnterOnTheFocused()
    focus("Back")

    pressEnterOnTheFocused()

    onNodeWithText("Skip Step").assertIsFocused()
  }

  @Test
  fun keepsItsButtonsInSightUnderALongText() = runComposeUiTest {
    show(LONG_TEXT, height = 260)

    onNodeWithText("End Tutorial").assertIsDisplayed()
  }
}
