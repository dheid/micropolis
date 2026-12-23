package micropolisj.presentation.compose.tools

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.junit.jupiter.api.Test

private const val ASKED_FOR = "The tutorial asks for this tool."

/** The mark of the tool that the tutorial asks for. */
@OptIn(ExperimentalTestApi::class)
class ToolPaletteMarkTest {
  private fun choice(name: String, mark: ToolMark?) =
    ToolChoice(name, "Tip of $name", ImageBitmap(48, 48), ImageBitmap(48, 48), false, mark) {}

  private fun ComposeUiTest.show(marked: String, height: Int = 800) = setContent {
    Box(Modifier.requiredSize(160.dp, height.dp)) {
      ToolPaletteContent(
        (1..12).map {
          listOf(choice("Tool $it", ToolMark(ASKED_FOR, 1).takeIf { _ -> marked == "Tool $it" }))
        },
        "",
        "",
      )
    }
  }

  private fun says(state: String) =
    SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, state)

  @Test
  fun tellsAScreenReaderWhichToolIsAskedFor() = runComposeUiTest {
    show("Tool 2")

    onNodeWithContentDescription("Tool 2").assert(says("$ASKED_FOR Tip of Tool 2"))
  }

  @Test
  fun saysNothingOfTheOtherTools() = runComposeUiTest {
    show("Tool 2")

    onNodeWithContentDescription("Tool 1").assert(says("Tip of Tool 1"))
  }

  @Test
  fun scrollsTheMarkedToolIntoView() = runComposeUiTest {
    show("Tool 12", height = 200)

    onNodeWithContentDescription("Tool 12").assertIsDisplayed()
  }
}
