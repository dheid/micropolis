package micropolisj.presentation.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.sidepanel.SIDE_PANEL_WIDTH

private const val PANEL_HEIGHT = 900

/**
 * Sets [content] in the width of the real side panel. The default test window is 1024 dp wide,
 * which lays the mini map out far taller than in the game and pushes what follows off screen.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.setContentInSidePanelSize(content: @Composable () -> Unit) = setContent {
  Box(Modifier.size(SIDE_PANEL_WIDTH.dp, PANEL_HEIGHT.dp)) { content() }
}
