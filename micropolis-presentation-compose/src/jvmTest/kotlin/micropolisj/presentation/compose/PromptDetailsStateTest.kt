package micropolisj.presentation.compose

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class PromptDetailsStateTest {
  @Test
  fun tellsInTheLanguageOfThePlayerThatTheDetailsAreOpen() = runComposeUiTest {
    setContent {
      PromptContent(
        "Error",
        "the trace",
        "Details anzeigen",
        "eingeblendet",
        "ausgeblendet",
        listOf("OK"),
        defaultButton = 0,
        cancelButton = 0,
        onAnswer = {},
      )
    }

    onNodeWithText("Details anzeigen").performClick()

    onNodeWithText("Details anzeigen")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "eingeblendet"))
  }
}
