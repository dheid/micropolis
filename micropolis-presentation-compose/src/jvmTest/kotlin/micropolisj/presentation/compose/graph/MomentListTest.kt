package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.statistics.ChronicleEvent
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/** The list of the moments below the plot of the graphs. */
@OptIn(ExperimentalTestApi::class)
class MomentListTest {
  private val board =
    momentBoard(ChronicleEvent.TORNADO to QUARTER_AGO, ChronicleEvent.TAXES_RAISED to 0)

  private fun ComposeUiTest.show(shown: GraphBoard = board) {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        GraphScreen(shown, InterfaceTheme.LIGHT)
      }
    }
  }

  @Test
  fun namesTheSortOfAMomentWithItsLine() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Disaster: ", substring = true).assertExists()
  }

  @Test
  fun showsNoListWithoutMoments() = runComposeUiTest {
    show(momentBoard())

    onNodeWithTag("graph-moments").assertDoesNotExist()
  }

  @Test
  fun takesTheFocus() = runComposeUiTest {
    show()

    onNodeWithTag("graph-moments").requestFocus()

    onNodeWithTag("graph-moments").assertIsFocused()
  }

  @Test
  fun movesToTheOlderMomentWithTheArrowKeys() = runComposeUiTest {
    show()
    onNodeWithTag("graph-moments").requestFocus()

    onNodeWithTag("graph-moments").performKeyInput { pressKey(Key.DirectionDown) }

    onNodeWithContentDescription("Disaster: ", substring = true).assertIsSelected()
  }
}
