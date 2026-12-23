package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.unit.Constraints
import micropolisj.presentation.compose.notification.LocalNoticeBesideCard

// of the height of the map, so that the notice above the card of the tutorial keeps room
private const val CARD_SHARE = 0.5f

/**
 * The [map] with the [notice] and the card of the [tutorial] on top of it. While a pointer button
 * is held on the map, as for drawing with a tool, neither is painted, so that they never cover what
 * is being built.
 */
@Composable
internal fun MapWithNotice(
  map: @Composable () -> Unit,
  notice: @Composable () -> Unit,
  tutorial: @Composable () -> Unit = {},
) {
  var pressed by remember { mutableStateOf(false) }
  Box(propagateMinConstraints = true) {
    Box(
      Modifier.pointerInput(Unit) {
        awaitPointerEventScope {
          while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            pressed = event.changes.any { it.pressed }
          }
        }
      },
      propagateMinConstraints = true,
    ) {
      map()
    }
    MapCards(notice, tutorial, Modifier.matchParentSize().alpha(if (pressed) 0f else 1f))
  }
}

/**
 * The card of the [tutorial] in the bottom left corner and the [notice] in the room above it, which
 * is all of it without a card, so that the two never overlap. Beside a notice the card takes at
 * most [CARD_SHARE] of the height.
 */
@Composable
private fun MapCards(
  notice: @Composable () -> Unit,
  tutorial: @Composable () -> Unit,
  modifier: Modifier,
) {
  SubcomposeLayout(modifier) { constraints ->
    val width = constraints.maxWidth
    val height = constraints.maxHeight
    // the card first, so that the notice knows whether it shares the map
    val tutorials = subcompose("tutorial", tutorial)
    val notices =
      subcompose("notice") {
        CompositionLocalProvider(LocalNoticeBesideCard provides tutorials.isNotEmpty()) { notice() }
      }
    val share = if (notices.isEmpty()) 1f else CARD_SHARE
    val cardRoom = Constraints(maxWidth = width, maxHeight = (height * share).toInt())
    val cards = tutorials.map { it.measure(cardRoom) }
    val above = height - (cards.maxOfOrNull { it.height } ?: 0)
    val open = notices.map { it.measure(Constraints.fixed(width, above)) }
    layout(width, height) {
      open.forEach { it.place(0, 0) }
      cards.forEach { it.place(0, height - it.height) }
    }
  }
}
