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
import androidx.compose.ui.unit.dp
import micropolisj.presentation.compose.theme.MicropolisTheme

/**
 * The content of a dialog that may be higher than its window, as at a large interface size on a
 * small screen: it scrolls then, with a scroll bar that shows that there is more.
 */
@Composable
public fun ScrollingForm(
  verticalArrangement: Arrangement.Vertical = Arrangement.Top,
  content: @Composable ColumnScope.() -> Unit,
) {
  val state = rememberScrollState()
  Box {
    val scrolls = state.canScrollForward || state.canScrollBackward
    Column(
      Modifier.verticalScroll(state)
        .padding(end = if (scrolls) MicropolisTheme.spacing.m else 0.dp),
      verticalArrangement,
      content = content,
    )
    if (scrolls) {
      FormScrollbar(state, Modifier.matchParentSize(), Alignment.CenterEnd)
    }
  }
}

/** The scroll bar of the system at [alignment] in the space [modifier] gives it. */
@Composable
internal expect fun FormScrollbar(state: ScrollState, modifier: Modifier, alignment: Alignment)
