package micropolisj.presentation.compose.graph

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInParent
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * The rows of a list in [scroll] that may be taller than the list shows, as in a low pane: the up
 * and down arrows first bring the rest of the selected row into view, so that the keyboard alone
 * reads all of it.
 */
internal class TallRows(private val scroll: ScrollState, private val scope: CoroutineScope) {
  private val spans = mutableMapOf<Int, IntRange>()

  /** Notes where the row [index] lies in the content of the list. */
  fun placed(index: Int, row: LayoutCoordinates) {
    val top = row.positionInParent().y.roundToInt()
    spans[index] = top..top + row.size.height
  }

  /** Scrolls on within the [selected] row and tells whether [event] was used for that. */
  fun scrollsWithin(event: KeyEvent, selected: Int): Boolean {
    val span = spans[selected] ?: return false
    if (event.type != KeyEventType.KeyDown) {
      return false
    }
    val view = scroll.viewportSize
    val hidden =
      when (event.key) {
        Key.DirectionUp -> (span.first - scroll.value).coerceIn(-view, 0)
        Key.DirectionDown -> (span.last - scroll.value - view).coerceIn(0, view)
        else -> 0
      }
    if (hidden != 0) {
      scope.launch { scroll.scrollBy(hidden.toFloat()) }
    }
    return hidden != 0
  }
}

@Composable
internal fun rememberTallRows(scroll: ScrollState): TallRows {
  val scope = rememberCoroutineScope()
  return remember(scroll) { TallRows(scroll, scope) }
}
