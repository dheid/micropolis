package micropolisj.presentation.compose.tooltip

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged

/**
 * Shows [tip] at [position] while the pointer is over the control of [content] or it has the focus,
 * unless it is suppressed, because the control shows the text in another way. The control puts the
 * modifier it gets before the one that makes it focusable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HoverTip(
  tip: String,
  position: TooltipAnchorPosition,
  isSuppressed: Boolean = false,
  content: @Composable (Modifier) -> Unit,
) {
  val tooltip = rememberTooltipState()
  var focused by remember { mutableStateOf(false) }
  // the tip also shows for the player who uses the keyboard
  LaunchedEffect(focused, isSuppressed) {
    if (focused && !isSuppressed) tooltip.show() else tooltip.dismiss()
  }
  TooltipBox(
    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(position),
    tooltip = { PlainTooltip { Text(tip) } },
    state = tooltip,
    enableUserInput = !isSuppressed,
  ) {
    content(Modifier.onFocusChanged { focused = it.isFocused })
  }
}
