package micropolisj.presentation.compose.tools

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import org.junit.jupiter.api.Test

private const val COLUMN_WIDTH = 156
private const val LOW_WINDOW = 120
private const val ICON = 34
private const val ROWS = 8
private const val LAST = "Tool 7"

/** With the buildings of the modern mode the palette is higher than a low window. */
@OptIn(ExperimentalTestApi::class)
class ToolPaletteScrollTest {
  private fun choice(name: String) =
    ToolChoice(name, name, ImageBitmap(ICON, ICON), ImageBitmap(ICON, ICON), selected = false) {}

  private fun ComposeUiTest.showInALowWindow() = setContent {
    MicropolisTheme(InterfaceTheme.LIGHT) {
      Box(Modifier.requiredSize(COLUMN_WIDTH.dp, LOW_WINDOW.dp)) {
        ToolPaletteContent(List(ROWS) { listOf(choice("Tool $it")) }, "", "")
      }
    }
  }

  @Test
  fun startsAtTheFirstTool() = runComposeUiTest {
    showInALowWindow()

    onNodeWithContentDescription(LAST).assertIsNotDisplayed()
  }

  @Test
  fun scrollsToTheLastTool() = runComposeUiTest {
    showInALowWindow()

    onNodeWithContentDescription(LAST).performScrollTo().assertIsDisplayed()
  }

  @Test
  fun followsTheKeyboardToAToolBelowTheEdge() = runComposeUiTest {
    showInALowWindow()

    onNodeWithContentDescription(LAST).requestFocus().assertIsDisplayed()
  }
}
