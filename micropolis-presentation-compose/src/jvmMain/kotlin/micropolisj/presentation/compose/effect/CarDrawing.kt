package micropolisj.presentation.compose.effect

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import micropolisj.presentation.client.maplook.CarPicture
import micropolisj.presentation.client.maplook.TrafficFlow

/** The edge of a tile in the classic pixels that a car is drawn in. */
private const val CLASSIC_TILE = 16f

/**
 * Draws [cars] on a map of tiles [tileSize] large, [night] lit, a row shaken by [rowOffset] moving
 * with its cars.
 */
internal fun DrawScope.drawCars(
  cars: TrafficFlow,
  tileSize: Int,
  night: Boolean,
  rowOffset: (Int) -> Int,
) {
  val toMap = tileSize / CLASSIC_TILE
  scale(toMap, pivot = Offset.Zero) {
    cars.forEach { x, y, heading, color ->
      val shake = rowOffset(y.toInt()) / toMap
      CarPicture.draw(x, y, heading, color, night) { left, top, width, height, argb ->
        drawRect(
          Color(argb),
          topLeft = Offset(left + shake, top.toFloat()),
          size = Size(width.toFloat(), height.toFloat()),
        )
      }
    }
  }
}
