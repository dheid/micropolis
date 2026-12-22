package micropolisj.presentation.compose.graph

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.compose.InterfaceScale
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The pane of the graphs in German at 200 % in a window 1024 px wide: the legend is wider. */
@OptIn(ExperimentalTestApi::class)
class GraphNarrowPaneTest {
  private fun ComposeUiTest.showAt200Percent() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.GERMAN) {
      Box(Modifier.requiredSize(1024.dp, 352.dp)) {
        InterfaceScale(2f) {
          GraphScreen(
            GraphBoard(seededHistory(), seededEvents()) { true },
            InterfaceTheme.LIGHT,
          )
        }
      }
    }
  }

  @Test
  fun keepsRoomForThePlot() = runComposeUiTest {
    showAt200Percent()

    val plot = onNodeWithContentDescription("Diagramm", substring = true).fetchSemanticsNode()

    assertThat(plot.size.width).isGreaterThanOrEqualTo(300)
  }

  @Test
  fun reachesTheLastCurveByScrolling() = runComposeUiTest {
    showAt200Percent()

    onNodeWithText("Stromverbrauch").performScrollTo().assertIsDisplayed()
  }
}
