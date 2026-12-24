package micropolisj.presentation.compose.card

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import micropolisj.presentation.compose.theme.MicropolisTheme

// the room between the place and its card
private val CARD_GAP = 12.dp

/**
 * Outlines [place], in pixels of the map, in the accent and lays out the [card] with the given
 * modifier beside it: on its left where the right has no room, and always on the map.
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
          val right = place.right + gap
          val x =
            if (right + placeable.width <= constraints.maxWidth) right
            else place.left - gap - placeable.width
          val y = place.center.y - placeable.height / 2
          placeable.place(
            x.roundToInt().coerceIn(0, (constraints.maxWidth - placeable.width).coerceAtLeast(0)),
            y.roundToInt().coerceIn(0, (constraints.maxHeight - placeable.height).coerceAtLeast(0)),
          )
        }
      }
    )
  }
}
