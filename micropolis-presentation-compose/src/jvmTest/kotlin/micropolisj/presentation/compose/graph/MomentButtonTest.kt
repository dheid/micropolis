package micropolisj.presentation.compose.graph

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.gameplay.statistics.History
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val BUTTON = "Marked Moments (2)"
private val TALL = 400.dp

/** Which of the button and the list of the moments a pane of a height shows. */
@OptIn(ExperimentalTestApi::class)
class MomentButtonTest {
  @Test
  fun putsNoListBelowTheLowPlot() = runComposeUiTest {
    showPane(twoMoments())

    onNodeWithTag("graph-moments").assertDoesNotExist()
  }

  @Test
  fun offersTheMomentsOfALowPaneWithTheirNumber() = runComposeUiTest {
    showPane(twoMoments())

    onNodeWithText(BUTTON).assertExists()
  }

  @Test
  fun putsTheButtonBesideTheRange() = runComposeUiTest {
    showPane(twoMoments())

    val range = onNodeWithText("10 Years").fetchSemanticsNode().boundsInRoot

    assertThat(onNodeWithText(BUTTON).fetchSemanticsNode().boundsInRoot.top)
      .isLessThan(range.bottom)
  }

  @Test
  fun tellsAScreenReaderThatTheButtonIsCollapsed() = runComposeUiTest {
    showPane(twoMoments())

    onNodeWithContentDescription("$BUTTON, Collapsed").assertExists()
  }

  @Test
  fun keepsThePlotOfTheLowPaneAsHighAsWithoutMoments() = runComposeUiTest {
    showPane(twoMoments())

    val plot = onNodeWithContentDescription("Graph: ", substring = true).fetchSemanticsNode()

    // the pane less its padding
    assertThat(plot.size.height).isGreaterThanOrEqualTo(GRAPHS_HEIGHT - 20)
  }

  @Test
  fun offersNoButtonInATallPane() = runComposeUiTest {
    showPane(twoMoments(), TALL)

    onNodeWithText(BUTTON).assertDoesNotExist()
  }

  @Test
  fun listsTheMomentsBelowATallPlot() = runComposeUiTest {
    showPane(twoMoments(), TALL)

    onNodeWithTag("graph-moments").assertExists()
  }

  @Test
  fun offersNoButtonWithoutMoments() = runComposeUiTest {
    showPane(momentBoard())

    onNodeWithText("Marked Moments", substring = true).assertDoesNotExist()
  }

  @Test
  fun offersNoButtonForAClassicCity() = runComposeUiTest {
    val board = twoMoments()
    board.showCity(History(), seededEvents())

    showPane(board)

    onNodeWithText("Marked Moments", substring = true).assertDoesNotExist()
  }
}
