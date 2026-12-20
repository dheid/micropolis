package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.client.minimap.VehicleMarker

/**
 * The marks of the vehicles and moving disasters of [city] over its small map, which fills the same
 * box. A moving sprite draws only this layer again, and only when a mark is at another pixel.
 */
@Composable
internal fun VehicleLayer(city: MapSource, modifier: Modifier = Modifier) {
  // read by the canvas alone; equal marks do not invalidate it
  val markers = remember(city) { mutableStateOf(VehicleMarker.shownOf(*city.sprites().get())) }

  DisposableEffect(city) {
    val listener =
      object : MapListener {
        fun read() {
          markers.value = VehicleMarker.shownOf(*city.sprites().get())
        }

        override fun spriteMoved(sprite: SpriteView) = read()

        override fun wholeMapChanged() = read()

        override fun tileChanged(xpos: Int, ypos: Int) = Unit

        override fun tilesAnimated() = Unit

        override fun mapOverlayDataChanged() = Unit
      }
    city.events().subscribe(listener)
    listener.read()
    onDispose { city.events().unsubscribe(listener) }
  }

  Canvas(modifier) {
    val scale = size.width / (city.tiles().width * MiniMapScene.TILE_SIZE)
    markers.value.forEach { drawVehicle(it.kind(), it.x() * scale, it.y() * scale, scale) }
  }
}
