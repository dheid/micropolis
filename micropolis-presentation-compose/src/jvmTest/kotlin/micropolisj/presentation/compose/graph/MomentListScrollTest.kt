package micropolisj.presentation.compose.graph

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.statistics.ChronicleEvent
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/**
 * The list in a pane so narrow that one moment does not fit into the lowest list below the plot.
 */
@OptIn(ExperimentalTestApi::class)
class MomentListScrollTest {
  private val board =
    momentBoard(ChronicleEvent.TORNADO to QUARTER_AGO, ChronicleEvent.CRIME_SOLVED to 0)

  @Test
  fun readsTheRestOfATallMomentBeforeMovingOn() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        Box(Modifier.size(330.dp, 260.dp)) { GraphScreen(board, InterfaceTheme.LIGHT) }
      }
    }
    onNodeWithTag("graph-moments").requestFocus()

    onNodeWithTag("graph-moments").performKeyInput { pressKey(Key.DirectionDown) }

    onNodeWithContentDescription("crime", substring = true).assertIsSelected()
  }
}
