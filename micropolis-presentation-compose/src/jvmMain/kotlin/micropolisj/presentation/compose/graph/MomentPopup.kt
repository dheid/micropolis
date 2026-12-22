package micropolisj.presentation.compose.graph

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import micropolisj.presentation.client.graph.GraphView
import micropolisj.presentation.client.graph.MomentLines
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.formatGuiText
import micropolisj.presentation.compose.guiText
import micropolisj.presentation.compose.theme.MicropolisTheme
import micropolisj.presentation.compose.window.closedByEscape

// the most: room for several whole moments; a lower window makes the popup lower
private val POPUP_WIDTH = 360.dp
private val POPUP_HEIGHT = 240.dp
private val POPUP_SHADOW = 3.dp
// above and below the two lines of a wrapped label, for which the low pane has little room
private val TEXT_ROOM = 2.dp

/**
 * The button of a pane too low for the list of the moments of [view]: it names their number and
 * opens the list in a popup, which takes the focus and gives it back when it closes.
 */
@Composable
internal fun MomentButton(view: GraphView, modifier: Modifier = Modifier) {
  val locale = LocalGuiLocale.current
  val label = formatGuiText(locale, "graph.moments_button", arrayOf<Any>(view.moments().size))
  var open by remember { mutableStateOf(false) }
  val state = guiText(if (open) "prompt.details_expanded" else "prompt.details_collapsed")
  val button = remember { FocusRequester() }
  // one box, which the popup takes as its anchor
  Box(modifier) {
    OutlinedButton(
      onClick = { open = !open },
      Modifier.focusRequester(button)
        .focusRing()
        .heightIn(min = MicropolisTheme.sizes.control)
        // the desktop hands no state description to screen readers
        .semantics { contentDescription = "$label, $state" },
      shape = MicropolisTheme.shapes.control,
      contentPadding = PaddingValues(MicropolisTheme.spacing.xs, TEXT_ROOM),
    ) {
      Text(label)
    }
    if (open) {
      MomentPopup(view) {
        open = false
        button.requestFocus()
      }
    }
  }
}

@Composable
private fun MomentPopup(view: GraphView, close: () -> Unit) {
  val locale = LocalGuiLocale.current
  val lines = remember(view.moments(), locale) { MomentLines.newestFirst(view.moments()) }
  val list = remember { FocusRequester() }
  Popup(
    popupPositionProvider = BesideButton,
    onDismissRequest = close,
    properties = PopupProperties(focusable = true),
  ) {
    Surface(
      shape = MicropolisTheme.shapes.surface,
      color = MaterialTheme.colorScheme.surfaceContainer,
      shadowElevation = POPUP_SHADOW,
    ) {
      MomentList(
        lines,
        Modifier.width(POPUP_WIDTH)
          .heightIn(max = POPUP_HEIGHT)
          .padding(MicropolisTheme.spacing.s)
          .focusRequester(list)
          .closedByEscape(close),
      )
    }
    LaunchedEffect(Unit) { list.requestFocus() }
  }
}

/** Above the button, or below it where there is more room, and always within the window. */
private object BesideButton : PopupPositionProvider {
  override fun calculatePosition(
    anchorBounds: IntRect,
    windowSize: IntSize,
    layoutDirection: LayoutDirection,
    popupContentSize: IntSize,
  ): IntOffset = popupPlace(anchorBounds, windowSize, popupContentSize)
}

/** Where a popup of [size] goes by a button at [anchor] in a [window]. */
internal fun popupPlace(anchor: IntRect, window: IntSize, size: IntSize): IntOffset {
  val above = anchor.top - size.height
  val below = anchor.bottom
  val top = if (above >= 0 || anchor.top > window.height - anchor.bottom) above else below
  return IntOffset(
    anchor.left.coerceIn(0, (window.width - size.width).coerceAtLeast(0)),
    top.coerceIn(0, (window.height - size.height).coerceAtLeast(0)),
  )
}
