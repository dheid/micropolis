package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.client.demand.DemandBars
import micropolisj.presentation.client.layout.FoldingPart
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val PARTS = listOf("menu", "demand", "status", "tools", "map", "graphs", "side")

@OptIn(ExperimentalTestApi::class)
class GameWindowLayoutTest {
  @Composable
  private fun Window(width: Dp, height: Dp) {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Box(Modifier.requiredSize(width, height).testTag("window")) {
        GameWindowLayout(
          WindowSlots(
            menuBar = { Box(Modifier.fillMaxWidth().height(32.dp).testTag("menu")) },
            demand = {
              Box(
                Modifier.size(DemandBars.PICTURE_WIDTH.dp, DemandBars.PICTURE_HEIGHT.dp)
                  .testTag("demand")
              )
            },
            status = { Part("status") },
            tools = { Part("tools") },
            map = { Part("map") },
            graphs = { Part("graphs") },
            side = { Part("side") },
          ),
          WindowFolds(FoldingPart.fixedSize(), FoldingPart.resizable(), FoldingPart.resizable()),
          windowLayout(menuBar = true),
          zoom = 1f,
        )
      }
    }
  }

  @Composable
  private fun Part(tag: String) {
    Box(Modifier.fillMaxSize().testTag(tag))
  }

  private fun ComposeUiTest.partsOutsideTheWindow(): List<String> {
    val window = onNodeWithTag("window").getUnclippedBoundsInRoot()
    return PARTS.filter {
      val part = onNodeWithTag(it).getUnclippedBoundsInRoot()
      part.left < window.left ||
        part.top < window.top ||
        part.right > window.right ||
        part.bottom > window.bottom ||
        part.right <= part.left ||
        part.bottom <= part.top
    }
  }

  @Test
  fun everyPartLiesWithinAWindowOf1280To800() = runComposeUiTest {
    setContent { Window(1280.dp, 800.dp) }

    assertThat(partsOutsideTheWindow()).isEmpty()
  }

  @Test
  fun theSidePanelFoldsInAWindowTooNarrowForIt() = runComposeUiTest {
    setContent { Window(700.dp, 800.dp) }

    onNodeWithTag("side").assertDoesNotExist()
  }

  @Test
  fun theGraphsStayInAWindowThatIsOnlyNarrow() = runComposeUiTest {
    setContent { Window(700.dp, 800.dp) }

    onNodeWithTag("graphs").assertExists()
  }

  @Test
  fun theGraphsFoldInAWindowTooLowForThem() = runComposeUiTest {
    setContent { Window(1280.dp, 420.dp) }

    onNodeWithTag("graphs").assertDoesNotExist()
  }

  @Test
  fun theToolsNeverFoldByThemselves() = runComposeUiTest {
    setContent { Window(300.dp, 300.dp) }

    onNodeWithTag("tools").assertExists()
  }
}
