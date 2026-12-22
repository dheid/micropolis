package micropolisj.presentation.compose.graph

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.statistics.ChronicleEvent
import micropolisj.presentation.client.graph.GraphBoard
import micropolisj.presentation.compose.LocalGuiLocale

internal fun twoMoments(): GraphBoard =
  momentBoard(ChronicleEvent.TORNADO to QUARTER_AGO, ChronicleEvent.TAXES_RAISED to 0)

/** The graphs of [board] in a pane of the height the window folds them out with, or [height]. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.showPane(board: GraphBoard, height: Dp = GRAPHS_HEIGHT.dp) = setContent {
  CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
    Box(Modifier.requiredSize(1024.dp, height)) { GraphScreen(board, InterfaceTheme.LIGHT) }
  }
}

/** The graphs at the foot of a window, as the game folds them out. */
@Composable
internal fun FootPane(theme: InterfaceTheme, board: GraphBoard, height: Dp = GRAPHS_HEIGHT.dp) {
  Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomStart) {
    Box(Modifier.fillMaxWidth().height(height)) { GraphScreen(board, theme) }
  }
}
