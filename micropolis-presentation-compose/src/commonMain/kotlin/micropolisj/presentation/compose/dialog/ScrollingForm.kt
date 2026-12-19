package micropolisj.presentation.compose.dialog

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The content of a dialog that may be higher than its window, as at a large interface size on a
 * small screen: it scrolls then, with a scroll bar at the edge that shows that there is more. The
 * content is set in by [padding], which scrolls with it.
 */
@Composable
public fun ScrollingForm(
  verticalArrangement: Arrangement.Vertical = Arrangement.Top,
  padding: Dp = 0.dp,
  content: @Composable ColumnScope.() -> Unit,
) {
  val state = rememberScrollState()
  Box {
    Column(
      Modifier.verticalScroll(state).padding(padding),
      verticalArrangement,
      content = content,
    )
    if (state.canScrollForward || state.canScrollBackward) {
      FormScrollbar(state, Modifier.matchParentSize(), Alignment.CenterEnd)
    }
  }
}

/** The scroll bar of the system at [alignment] in the space [modifier] gives it. */
@Composable
internal expect fun FormScrollbar(state: ScrollState, modifier: Modifier, alignment: Alignment)
