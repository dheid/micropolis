package micropolisj.presentation.compose.effect

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import micropolisj.presentation.client.maplook.CarPicture
import micropolisj.presentation.client.maplook.PixelSink
import micropolisj.presentation.client.maplook.TrafficFlow

/** The edge of a tile in the classic pixels that a car is drawn in. */
private const val CLASSIC_TILE = 16f

/** The edge of a tile in the pixels that a car with a roof is drawn in. */
private const val FINE_TILE = 32f

/**
 * Draws [cars] on a map of tiles [tileSize] large, [night] lit, a row shaken by [rowOffset] moving
 * with its cars. With [roofed] the cars are shaped as the painted ones of the modern mode. One
 * rectangle at a time and not in a `RectBatch`, whose corners have no anti-aliasing: a car would
 * jump and change its size at most zooms. One sink serves all cars, so that a frame makes no object
 * for each.
 */
internal fun DrawScope.drawCars(
  cars: TrafficFlow,
  tileSize: Int,
  night: Boolean,
  roofed: Boolean,
  rowOffset: (Int) -> Int,
) {
  val toMap = tileSize / if (roofed) FINE_TILE else CLASSIC_TILE
  scale(toMap, pivot = Offset.Zero) {
    var shake = 0f
    val pixels = PixelSink { left, top, width, height, argb ->
      drawRect(
        Color(argb),
        topLeft = Offset(left + shake, top.toFloat()),
        size = Size(width.toFloat(), height.toFloat()),
      )
    }
    cars.forEach { x, y, heading, color ->
      shake = rowOffset(y.toInt()) / toMap
      if (roofed) {
        CarPicture.drawRoofed(x, y, heading, color, night, pixels)
      } else {
        CarPicture.draw(x, y, heading, color, night, pixels)
      }
    }
  }
}
