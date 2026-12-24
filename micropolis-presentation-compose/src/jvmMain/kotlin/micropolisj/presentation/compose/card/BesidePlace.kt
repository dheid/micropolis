package micropolisj.presentation.compose.card

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toOffset
import androidx.compose.ui.unit.toSize
import kotlin.math.roundToInt
import micropolisj.presentation.compose.theme.MicropolisTheme

// the room between the place and its card
private val CARD_GAP = 12.dp

/**
 * Outlines [place], in pixels of the map, in the accent and lays out the [card] with the given
 * modifier beside it, always on the map.
 */
@Composable
internal fun BesidePlace(place: Rect, card: @Composable (Modifier) -> Unit) {
  val gap = with(LocalDensity.current) { CARD_GAP.toPx() }
  Box(Modifier.fillMaxSize()) {
    Box(
      Modifier.offset { IntOffset(place.left.roundToInt(), place.top.roundToInt()) }
        .size(
          with(LocalDensity.current) { place.width.toDp() },
          with(LocalDensity.current) { place.height.toDp() },
        )
        .border(MicropolisTheme.sizes.focusRing, MaterialTheme.colorScheme.primary)
    )
    card(
      Modifier.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(constraints.maxWidth, constraints.maxHeight) {
          val room = IntSize(constraints.maxWidth, constraints.maxHeight)
          placeable.place(cardCorner(place, IntSize(placeable.width, placeable.height), room, gap))
        }
      }
    )
  }
}

/**
 * Where the upper left corner of a [card] goes on a map as large as [room]: right of [place], or
 * else left, below or above, the first of them that leaves the place free. On a map too small for
 * all of them it goes where it covers the least of the place.
 */
internal fun cardCorner(place: Rect, card: IntSize, room: IntSize, gap: Float): IntOffset {
  val middle = Offset(place.center.x - card.width / 2f, place.center.y - card.height / 2f)
  return listOf(
      Offset(place.right + gap, middle.y),
      Offset(place.left - gap - card.width, middle.y),
      Offset(middle.x, place.bottom + gap),
      Offset(middle.x, place.top - gap - card.height),
    )
    .map { onMap(it, card, room) }
    .minBy { coveredBy(Rect(it.toOffset(), card.toSize()), place) }
}

private fun coveredBy(card: Rect, place: Rect): Float {
  val shared = card.intersect(place)
  return if (card.overlaps(place)) shared.width * shared.height else 0f
}

private fun onMap(corner: Offset, card: IntSize, room: IntSize): IntOffset =
  IntOffset(
    corner.x.roundToInt().coerceIn(0, (room.width - card.width).coerceAtLeast(0)),
    corner.y.roundToInt().coerceIn(0, (room.height - card.height).coerceAtLeast(0)),
  )
