package micropolisj.presentation.compose.minimap

import java.util.concurrent.atomic.AtomicInteger
import micropolisj.foundation.map.TileView
import micropolisj.foundation.timing.WindDirection
import micropolisj.foundation.view.CityCenter
import micropolisj.foundation.view.CityOverlays
import micropolisj.foundation.view.MapEventSource
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.OverlayView
import micropolisj.foundation.view.SpriteView

internal const val GOLDEN_WIDTH = 24
internal const val GOLDEN_HEIGHT = 16
private const val TILE_NUMBERS = 1024
private const val OVERLAY_CELL = 2

/** The value of the overlays at a place; the golden pictures were drawn with it. */
private fun goldenValue(x: Int, y: Int): Int = Math.floorMod(x * 31 + y * 57 + x * y, 256) - 50

private class GoldenTiles : TileView {
  override fun getWidth(): Int = GOLDEN_WIDTH

  override fun getHeight(): Int = GOLDEN_HEIGHT

  override fun getTile(xpos: Int, ypos: Int): Char =
    Math.floorMod(xpos * 37 + ypos * 91 + xpos * ypos * 7, TILE_NUMBERS).toChar()

  override fun isTilePowered(xpos: Int, ypos: Int): Boolean = (xpos + ypos) % 2 == 0

  override fun testBounds(xpos: Int, ypos: Int): Boolean = true
}

private class GoldenOverlay : OverlayView {
  override fun getCellSize(): Int = OVERLAY_CELL

  override fun getColumns(): Int = GOLDEN_WIDTH / OVERLAY_CELL

  override fun getRows(): Int = GOLDEN_HEIGHT / OVERLAY_CELL

  override fun cellAt(column: Int, row: Int): Int =
    goldenValue(column * OVERLAY_CELL, row * OVERLAY_CELL)

  override fun valueAt(xpos: Int, ypos: Int): Int = goldenValue(xpos, ypos)
}

/** The listeners of a city that tests change by hand. */
internal class Listeners : MapEventSource {
  val all = mutableListOf<MapListener>()
  val subscriptions = AtomicInteger()

  override fun subscribe(listener: MapListener) {
    all.add(listener)
    subscriptions.incrementAndGet()
  }

  override fun unsubscribe(listener: MapListener) {
    all.remove(listener)
  }
}

/** A city of [GOLDEN_WIDTH] by [GOLDEN_HEIGHT] tiles that looks the same on every run. */
internal fun goldenMap(
  events: MapEventSource = Listeners(),
  pollution: OverlayView = GoldenOverlay(),
  crime: OverlayView = GoldenOverlay(),
  landValue: OverlayView = GoldenOverlay(),
  sprites: () -> Array<SpriteView> = { emptyArray() },
): MapSource {
  val overlay = GoldenOverlay()
  val center =
    object : CityCenter {
      override fun getCenterX(): Int = 3

      override fun getCenterY(): Int = 2
    }
  return MapSource(
    GoldenTiles(),
    CityOverlays(
      pollution,
      crime,
      overlay,
      overlay,
      overlay,
      overlay,
      landValue,
      overlay,
      center,
    ),
    sprites,
    events,
    { WindDirection.EAST },
  )
}
