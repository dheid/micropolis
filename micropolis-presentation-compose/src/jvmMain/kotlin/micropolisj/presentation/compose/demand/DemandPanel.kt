package micropolisj.presentation.compose.demand

import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import micropolisj.presentation.compose.theme.MicropolisTheme

private val PANEL_WIDTH = 360.dp

/**
 * Whether the explanation of the demand is open: while the pointer is over the gauge or it has the
 * focus, until Escape closes it. A click gives the gauge the focus, so that it stays open.
 */
internal class DemandPanelState(private val pointer: MutableInteractionSource) {
  private val focus = FocusRequester()
  private var hasFocus by mutableStateOf(false)
  private var isHovered by mutableStateOf(false)
  private var isClosed by mutableStateOf(false)

  val isOpen: Boolean
    get() = (hasFocus || isHovered) && !isClosed

  /** Opens the explanation for a click, a tap or Enter. */
  fun open() {
    isClosed = false
    focus.requestFocus()
  }

  /** Follows the pointer; Escape stays closed only until the player has left the gauge. */
  @Composable
  fun Follow() {
    val hovered by pointer.collectIsHoveredAsState()
    LaunchedEffect(hovered, hasFocus) {
      isHovered = hovered
      if (!hovered && !hasFocus) isClosed = false
    }
  }

  /**
   * What the gauge needs to open and close the explanation; goes before what makes it focusable.
   */
  fun modifier(): Modifier =
    Modifier.focusRequester(focus)
      .onFocusChanged { hasFocus = it.isFocused }
      .hoverable(pointer)
      .onPreviewKeyEvent { event ->
        val closes = isOpen && event.type == KeyEventType.KeyDown && event.key == Key.Escape
        if (closes) isClosed = true
        closes
      }
}

@Composable
internal fun rememberDemandPanelState(): DemandPanelState {
  val state = remember { DemandPanelState(MutableInteractionSource()) }
  state.Follow()
  return state
}

/** [text] in a panel below the gauge, on top of the window, so that nothing moves. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DemandPanel(text: String) {
  // the place and the colors of a tooltip, which the panel stands in for
  Popup(TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below)) {
    Surface(
      shape = MicropolisTheme.shapes.control,
      color = MaterialTheme.colorScheme.inverseSurface,
      contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ) {
      Text(
        text,
        Modifier.testTag("demand.explanation")
          .widthIn(max = PANEL_WIDTH)
          .padding(MicropolisTheme.spacing.s),
      )
    }
  }
}
