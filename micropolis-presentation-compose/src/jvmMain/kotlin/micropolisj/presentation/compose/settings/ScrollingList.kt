package micropolisj.presentation.compose.settings

import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// the scrollbar does not cover the switches
private val SCROLLBAR_ROOM = 12.dp

/**
 * A list of the fixed [height] that scrolls in its own part, with a scrollbar that shows that there
 * is more; a focused row scrolls into view. The list keeps its height while it holds few rows, so
 * that the dialog around it does not jump. [tag] names it for the tests, its scrollbar is
 * `"$tag-scrollbar"`.
 */
@Composable
internal fun ScrollingList(height: Dp, tag: String, content: @Composable ColumnScope.() -> Unit) {
  val scroll = rememberScrollState()
  Box(Modifier.height(height).testTag(tag)) {
    Column(Modifier.verticalScroll(scroll).padding(end = SCROLLBAR_ROOM), content = content)
    if (scroll.maxValue > 0) {
      VerticalScrollbar(
        rememberScrollbarAdapter(scroll),
        Modifier.align(Alignment.CenterEnd).fillMaxHeight().testTag("$tag-scrollbar"),
      )
    }
  }
}
