package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.MapSource
import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView
import micropolisj.presentation.client.maplook.effect.MiniMapLook
import micropolisj.presentation.client.minimap.MiniMapPulse
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.client.minimap.VehicleMarker
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.motion.rememberCycleClock

private val DISASTERS = setOf(SpriteKind.GOD, SpriteKind.TOR)

/**
 * The marks of the vehicles and moving disasters of [city] over its small map, which fills the same
 * box. A moving sprite draws only this layer again, and only when a mark is at another pixel. With
 * a moving [look] and a GPU a ring pulses around a moving disaster.
 */
@Composable
internal fun VehicleLayer(
  city: MapSource,
  modifier: Modifier = Modifier,
  look: MiniMapLook? = null,
) {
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

  // the ring only moves with a look that moves, and its clock runs only while a disaster is there
  val pulses = look != null && look.isMoving() && LocalGpuRendering.current
  val millis by
    rememberCycleClock(
      active = { markers.value.any { it.kind() in DISASTERS } },
      isOn = pulses,
      isReduced = false,
      framesPerSecond = MiniMapPulse.PULSE_FRAMES_PER_SECOND,
      cycleMillis = MiniMapPulse.PULSE_MILLIS,
    )

  Canvas(modifier) {
    val scale = size.width / (city.tiles().width * MiniMapScene.TILE_SIZE)
    markers.value.forEach {
      val x = it.x() * scale
      val y = it.y() * scale
      drawVehicle(it.kind(), x, y, scale)
      if (pulses && it.kind() in DISASTERS) {
        drawPulse(x, y, scale, MiniMapPulse.after(millis.toLong()))
      }
    }
  }
}
