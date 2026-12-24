package micropolisj.presentation.compose.minimap

import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.map.TileView
import micropolisj.foundation.timing.WindDirection
import micropolisj.foundation.view.CityCenter
import micropolisj.foundation.view.CityOverlays
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.OverlayView
import micropolisj.foundation.view.SpriteView

/** A tile that conducts power but is no zone, drawn gray on the map of the power grid. */
internal const val POWER_LINE_TILE: Char = 240.toChar()

/** The gray of a tile that conducts power, on the map of the power grid. */
internal const val CONDUCTIVE_GRAY = 0xffbfbfbf.toInt()

/** The yellow of a powered zone, on the map of the power grid. */
internal const val POWERED_YELLOW = 0xfffff27a.toInt()

private class StripedTiles(
  private val width: Int,
  private val evenColumn: Char,
  private val oddColumn: Char,
) : TileView {
  override fun getWidth(): Int = width

  override fun getHeight(): Int = GOLDEN_HEIGHT

  override fun getTile(xpos: Int, ypos: Int): Char = if (xpos % 2 == 0) evenColumn else oddColumn

  override fun isTilePowered(xpos: Int, ypos: Int): Boolean = true

  override fun testBounds(xpos: Int, ypos: Int): Boolean = true
}

private object NoOverlay : OverlayView {
  override fun getCellSize(): Int = 2

  override fun getColumns(): Int = GOLDEN_WIDTH / 2

  override fun getRows(): Int = GOLDEN_HEIGHT / 2

  override fun cellAt(column: Int, row: Int): Int = 0

  override fun valueAt(xpos: Int, ypos: Int): Int = 0
}

/**
 * A city of [GOLDEN_WIDTH] by [GOLDEN_HEIGHT] tiles whose columns alternate between the two tiles,
 * so that the map of the power grid shows [CONDUCTIVE_GRAY] and [POWERED_YELLOW] in stripes.
 */
internal fun stripedMap(
  evenColumn: Char = POWER_LINE_TILE,
  oddColumn: Char = TileConstants.RESCLR,
): MapSource {
  val center =
    object : CityCenter {
      override fun getCenterX(): Int = 3

      override fun getCenterY(): Int = 2
    }
  val overlays =
    CityOverlays(
      NoOverlay,
      NoOverlay,
      NoOverlay,
      NoOverlay,
      NoOverlay,
      NoOverlay,
      NoOverlay,
      NoOverlay,
      center,
    )
  return MapSource(
    StripedTiles(GOLDEN_WIDTH, evenColumn, oddColumn),
    overlays,
    { emptyArray<SpriteView>() },
    Listeners(),
    { WindDirection.EAST },
  )
}
