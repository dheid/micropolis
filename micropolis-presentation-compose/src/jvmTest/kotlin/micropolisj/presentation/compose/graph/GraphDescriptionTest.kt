package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.statistics.History
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/** The chart is a picture, so its description carries what a screen reader needs from it. */
@OptIn(ExperimentalTestApi::class)
class GraphDescriptionTest {
  private fun history(newestMoney: Int, oldestMoney: Int): History {
    val history = History()
    history.cityTime = 4 * 12 * 130
    history.money[0] = newestMoney
    history.money[119] = oldestMoney
    history.pollution[0] = 30
    history.pollution[119] = 30
    return history
  }

  private fun androidx.compose.ui.test.ComposeUiTest.show(board: GraphBoard) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      GraphScreen(board, InterfaceTheme.LIGHT)
    }
  }

  @Test
  fun namesTheCurvesShownWithTheChart() = runComposeUiTest {
    show(seededBoard())

    onNodeWithContentDescription("Graph: ", substring = true).assertExists()
  }

  @Test
  fun givesTheNewestValueAndTheCourseOfARisingCurve() = runComposeUiTest {
    show(GraphBoard(history(4200, 100), seededEvents()))

    onNodeWithContentDescription("Cash Flow: $4,200, Rising", substring = true).assertExists()
  }

  @Test
  fun givesTheCourseOfAFallingCurve() = runComposeUiTest {
    show(GraphBoard(history(100, 4200), seededEvents()))

    onNodeWithContentDescription("Cash Flow: $100, Falling", substring = true).assertExists()
  }

  @Test
  fun callsACurveThatDidNotMoveSteady() = runComposeUiTest {
    show(GraphBoard(history(4200, 100), seededEvents()))

    onNodeWithContentDescription("Pollution: 30, Steady", substring = true).assertExists()
  }

  @Test
  fun isAPictureForAScreenReader() = runComposeUiTest {
    show(seededBoard())

    onNodeWithContentDescription("Graph: ", substring = true)
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Image))
  }
}
