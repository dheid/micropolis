package micropolisj.presentation.compose.tools

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val COLUMN_WIDTH = 156
private const val ICON = 34

/** The buttons keep a little room between them, the palette sits in the middle of its column. */
@OptIn(ExperimentalTestApi::class)
class ToolPaletteLayoutTest {
  private fun choice(name: String, selected: Boolean) =
    ToolChoice(name, name, ImageBitmap(ICON, ICON), ImageBitmap(ICON, ICON), selected) {}

  private fun ComposeUiTest.show() = setContent {
    MicropolisTheme(InterfaceTheme.LIGHT) {
      Box(Modifier.requiredWidth(COLUMN_WIDTH.dp)) {
        ToolPaletteContent(
          listOf(listOf(choice("Bulldozer", false), choice("Wire", true))),
          "Wire",
          "$5",
        )
      }
    }
  }

  private fun ComposeUiTest.bounds(name: String): Rect =
    onNodeWithContentDescription(name).fetchSemanticsNode().boundsInRoot

  @Test
  fun leavesAGapBetweenTheButtons() = runComposeUiTest {
    show()

    assertThat(bounds("Wire").left - bounds("Bulldozer").right).isEqualTo(4f)
  }

  @Test
  fun centresThePaletteInItsColumn() = runComposeUiTest {
    show()

    assertThat(bounds("Bulldozer").left).isEqualTo(COLUMN_WIDTH - bounds("Wire").right)
  }

  @Test
  fun ringsTheChosenToolWithTheAccent() = runComposeUiTest {
    show()
    val wire = bounds("Wire")
    val pixels = onAllRoot().captureToImage().toPixelMap()

    assertThat(pixels[wire.right.toInt() + 1, wire.center.y.toInt()])
      .isEqualTo(micropolisColorScheme(InterfaceTheme.LIGHT).primary)
  }

  private fun ComposeUiTest.onAllRoot() = onAllNodes(SemanticsMatcher("root") { it.isRoot })[0]
}
