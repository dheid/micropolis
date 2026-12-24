package micropolisj.presentation.compose.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import micropolisj.presentation.client.query.ZoneAnswer
import micropolisj.presentation.client.query.ZoneQueryBoard
import micropolisj.presentation.compose.card.BesidePlace
import micropolisj.presentation.compose.query.QueryCard
import micropolisj.presentation.compose.rememberModelState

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
  BesidePlace(Rect(Offset(left, top), Size(tile, tile))) {
    QueryCard(shown, board::dismiss, it, picture)
  }
}
