package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.statistics.History
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class GraphEmptyTest {
  private fun androidx.compose.ui.test.ComposeUiTest.show(board: GraphBoard) {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        GraphScreen(board, InterfaceTheme.LIGHT)
      }
    }
  }

  private fun newCity(): GraphBoard = GraphBoard(History(), seededEvents())

  @Test
  fun saysThatTheHistoryFillsIn() = runComposeUiTest {
    show(newCity())

    onNodeWithContentDescription(HINT, substring = true).assertExists()
  }

  @Test
  fun saysNothingOfThatForALongHistory() = runComposeUiTest {
    show(seededBoard())

    onNodeWithContentDescription(HINT, substring = true).assertDoesNotExist()
  }

  private companion object {
    const val HINT = "The history fills in as the years pass."
  }
}
