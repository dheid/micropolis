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
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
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
  private fun ComposeUiTest.showAt200Percent(
    board: GraphBoard = GraphBoard(seededHistory(), seededEvents()) { true },
    height: Dp = 352.dp,
  ) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.GERMAN) {
      Box(Modifier.requiredSize(1024.dp, height)) {
        InterfaceScale(2f) {
          GraphScreen(board, InterfaceTheme.LIGHT)
        }
      }
    }
  }

  @Test
  fun keepsRoomForThePlot() = runComposeUiTest {
    showAt200Percent()

    val plot = onNodeWithContentDescription("Diagramm", substring = true).fetchSemanticsNode()

    assertThat(plot.size.width).isGreaterThanOrEqualTo(260)
  }

  @Test
  fun reachesTheLastCurveByScrolling() = runComposeUiTest {
    showAt200Percent()

    onNodeWithText("Stromverbrauch").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun bringsAFocusedCurveBelowTheEdgeWholeIntoView() = runComposeUiTest {
    // so low that the last curve is cut with every font, a wide one like that of CI included
    showAt200Percent(twoMoments(), 280.dp)

    val whole = onNodeWithText("Wohngebiete").fetchSemanticsNode().size.height
    val last = onNodeWithText("Industriegebiete").requestFocus()

    assertThat(last.fetchSemanticsNode().boundsInRoot.height).isEqualTo(whole.toFloat())
  }
}
