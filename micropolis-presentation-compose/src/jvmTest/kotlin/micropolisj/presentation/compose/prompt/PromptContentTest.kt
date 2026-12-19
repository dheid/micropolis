package micropolisj.presentation.compose.prompt

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class PromptContentTest {
  private val answers = mutableListOf<Int>()

  private fun androidx.compose.ui.test.ComposeUiTest.show(details: String = "") = setContent {
    PromptContent(
      "Save?",
      details,
      "Show Details",
      "Expanded",
      "Collapsed",
      listOf("Don't Save", "Cancel", "Save"),
      defaultButton = 2,
      cancelButton = 1,
      onAnswer = { answers.add(it) },
    )
  }

  @Test
  fun reportsTheClickedButton() = runComposeUiTest {
    show()

    onNodeWithText("Don't Save").performClick()

    assertThat(answers).containsExactly(0)
  }

  @Test
  fun focusesTheDefaultButton() = runComposeUiTest {
    show()

    onNodeWithText("Save").assertIsFocused()
  }

  @Test
  fun enterChoosesTheDefaultButton() = runComposeUiTest {
    show()

    onNodeWithText("Save").performKeyInput { pressKey(Key.Enter) }

    assertThat(answers).containsExactly(2)
  }

  @Test
  fun escapeChoosesTheCancelButton() = runComposeUiTest {
    show()

    onNodeWithText("Save").performKeyInput { pressKey(Key.Escape) }

    assertThat(answers).containsExactly(1)
  }

  @Test
  fun hidesTheDetailsAtFirst() = runComposeUiTest {
    show("the trace")

    assertThat(onAllNodesWithText("the trace").fetchSemanticsNodes()).isEmpty()
  }

  @Test
  fun unfoldsTheDetails() = runComposeUiTest {
    show("the trace")

    onNodeWithText("Show Details").performClick()

    onNodeWithText("the trace").assertIsDisplayed()
  }

  @Test
  fun showsNoToggleWithoutDetails() = runComposeUiTest {
    show()

    assertThat(onAllNodesWithText("Show Details").fetchSemanticsNodes()).isEmpty()
  }
}
