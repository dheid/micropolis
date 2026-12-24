package micropolisj.presentation.compose.map

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.query.ZoneQueryBoard
import micropolisj.presentation.compose.focus.focusRing
import micropolisj.presentation.compose.query.QueryCard
import micropolisj.presentation.compose.rememberModelState
import micropolisj.presentation.compose.theme.MicropolisTheme

// the room between the queried place and its card
private val CARD_GAP = 12.dp

/**
 * The answer of the last query of [board], as a card on the map beside its place, which keeps an
 * outline in the accent; the card follows the map in [view], tiles [pixelScale] screen pixels per
 * pixel of the map, and stays within it. The [picture] shows the place in the title of the card.
 */
@Composable
internal fun QueryOverlay(
  board: ZoneQueryBoard,
  view: State<ViewSnapshot>,
  pixelScale: Float,
  picture: @Composable (ZoneAnswer) -> Unit,
) {
  val answer by
    rememberModelState(
      board,
      read = { it.answer().orElse(null) },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  val shown = answer ?: return
  // read only while a card is open, so that a scroll composes nothing without one
  val part = view.value
  val tile = part.tileSize * pixelScale
  val left = (shown.x * part.tileSize - part.originX) * pixelScale
  val top = (shown.y * part.tileSize - part.originY) * pixelScale
  val gap = with(LocalDensity.current) { CARD_GAP.toPx() }
  Box(Modifier.fillMaxSize()) {
    Box(
      Modifier.offset { IntOffset(left.roundToInt(), top.roundToInt()) }
        .size(with(LocalDensity.current) { tile.toDp() })
        .border(MicropolisTheme.sizes.focusRing, MaterialTheme.colorScheme.primary)
    )
    QueryCard(
      shown,
      board::dismiss,
      Modifier.layout { measurable, constraints ->
        val card = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
        layout(constraints.maxWidth, constraints.maxHeight) {
          // beside the place, on its left where the right has no room, and always on the map
          val right = left + tile + gap
          val x = if (right + card.width <= constraints.maxWidth) right else left - gap - card.width
          val y = top + tile / 2 - card.height / 2
          card.place(
            x.roundToInt().coerceIn(0, (constraints.maxWidth - card.width).coerceAtLeast(0)),
            y.roundToInt().coerceIn(0, (constraints.maxHeight - card.height).coerceAtLeast(0)),
          )
        }
      },
      picture,
    )
  }
}
