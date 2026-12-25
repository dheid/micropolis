package micropolisj.presentation.compose.newcity

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val REFUSAL = "That is not a code."

// Compose pastes with the key of the system the test runs on
private val PASTE_MODIFIER =
  if (System.getProperty("os.name").startsWith("Mac")) Key.MetaLeft else Key.CtrlLeft

/** The window that asks for a challenge code, used with the keyboard only. */
@OptIn(ExperimentalTestApi::class)
class ChallengeCodeContentTest {
  private val entered = mutableListOf<String>()
  private var left = 0

  private fun ComposeUiTest.show(refusal: String = "") = setContent {
    ChallengeCodeContent(
      ChallengeCodeTexts("Challenge Code", "Show the Challenge", "Cancel"),
      {
        entered.add(it)
        refusal
      },
    ) {
      left++
    }
  }

  private fun ComposeUiTest.field() = onNode(hasSetTextAction())

  private fun ComposeUiTest.press(key: Key) {
    field().performKeyInput { pressKey(key) }
    waitForIdle()
  }

  @Test
  fun startsInTheField() = runComposeUiTest {
    show()

    field().assertIsFocused()
  }

  @Test
  fun takesTheEnteredTextOnEnter() = runComposeUiTest {
    show()
    field().performTextInput("MPC1-ABC")

    press(Key.Enter)

    assertThat(entered).containsExactly("MPC1-ABC")
  }

  @Test
  fun takesAPastedTextWithTheKeyboard() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalClipboard provides HeldClipboard("Beat me: MPC1-ABC")) {
        ChallengeCodeContent(
          ChallengeCodeTexts("Challenge Code", "Show the Challenge", "Cancel"),
          {
            entered.add(it)
            ""
          },
        ) {}
      }
    }

    field().performKeyInput { withKeyDown(PASTE_MODIFIER) { pressKey(Key.V) } }
    waitForIdle()
    press(Key.Enter)

    assertThat(entered).containsExactly("Beat me: MPC1-ABC")
  }

  @Test
  fun readsOutWhyATextIsRefused() = runComposeUiTest {
    show(REFUSAL)

    press(Key.Enter)

    onNodeWithText(REFUSAL).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))
  }

  @Test
  fun leavesOnEscape() = runComposeUiTest {
    show()

    press(Key.Escape)

    assertThat(left).isEqualTo(1)
  }
}
