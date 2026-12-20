package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import micropolisj.presentation.client.maplook.CarPicture

/** Draws the cars of [scene] on the roads, below the sprites, a shaken row moving with its cars. */
internal fun DrawScope.drawCars(scene: MapScene) {
  val cars = scene.cars ?: return
  val toMap = scene.tileSize.toFloat() / SHEET_TILE
  scale(toMap, pivot = Offset.Zero) {
    cars.forEach { x, y, heading, color ->
      val shake = scene.rowOffset(y.toInt()) / toMap
      CarPicture.draw(x, y, heading, color, scene.night) { left, top, width, height, argb ->
        drawRect(
          Color(argb),
          topLeft = Offset(left + shake, top.toFloat()),
          size = Size(width.toFloat(), height.toFloat()),
        )
      }
    }
  }
}
