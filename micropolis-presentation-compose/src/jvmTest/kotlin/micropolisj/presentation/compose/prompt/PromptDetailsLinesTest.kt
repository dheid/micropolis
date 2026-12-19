package micropolisj.presentation.compose.prompt

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TRACE =
  "java.io.IOException: Cannot read city file Kobe.cty\n" +
    "\tat micropolisj.gameplay.persistence.CityFile.read(CityFile.java:1)"

/** The details keep each line of a stack trace on one line, as a terminal shows it. */
@OptIn(ExperimentalTestApi::class)
class PromptDetailsLinesTest {
  @Test
  fun keepsEachLineOfTheTraceOnOneLine() = runComposeUiTest {
    setContent {
      Box(Modifier.width(400.dp)) {
        PromptContent(
          "Error",
          TRACE,
          "Show Details",
          "shown",
          "hidden",
          listOf("OK"),
          defaultButton = 0,
          cancelButton = 0,
          onAnswer = {},
        )
      }
    }
    onNodeWithText("Show Details").performClick()
    val layouts = mutableListOf<TextLayoutResult>()

    onNodeWithText(TRACE)
      .fetchSemanticsNode()
      .config[SemanticsActions.GetTextLayoutResult]
      .action
      ?.invoke(layouts)

    assertThat(layouts.single().lineCount).isEqualTo(2)
  }
}
