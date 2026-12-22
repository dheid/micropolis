package micropolisj.presentation.compose.effect

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import micropolisj.presentation.client.map.MapView
import micropolisj.presentation.client.maplook.ShockWave
import micropolisj.presentation.compose.map.UNITS_PER_TILE

private const val WAVE_MILLIS = 600

/** The largest radius of the wave, half the width of its ring and its reach, in tiles. */
private const val WAVE_TILES = 7f

private const val WIDTH_TILES = 0.6f
private const val REACH_TILES = 0.4f

/**
 * Sends a shock [wave] over the map of [view] for each of the [explosions] while it [isOn], and
 * asks for frames only while a wave runs. [show] puts the wave into the effects of the map or takes
 * it out.
 */
@Composable
internal fun ShockWaveLoop(
  wave: ShockWaveEffect,
  explosions: MapExplosions,
  view: MapView,
  isOn: Boolean,
  pixelScale: Float,
  show: (Boolean) -> Unit,
) {
  LaunchedEffect(explosions, view, isOn, pixelScale) {
    if (!isOn) return@LaunchedEffect
    snapshotFlow { explosions.version }
      .drop(1)
      // a new explosion starts the wave anew
      .collectLatest {
        try {
          runWave(explosions.last, view, pixelScale) {
            wave.shape = it
            show(true)
          }
        } finally {
          show(false)
        }
      }
  }
}

/** Calls [draw] with the ring around [place] for every frame of one wave. */
private suspend fun runWave(
  place: IntOffset,
  view: MapView,
  pixelScale: Float,
  draw: (WaveShape) -> Unit,
) {
  val wave = ShockWave(WAVE_MILLIS, WAVE_TILES)
  var now = withFrameNanos { it }
  wave.start(now)
  while (wave.isRunning(now)) {
    // read for every frame, so that the wave follows the scrolling and the zoom
    val tile = view.tileSize * pixelScale
    val center =
      Offset(
        (place.x * view.tileSize / UNITS_PER_TILE - view.originX) * pixelScale,
        (place.y * view.tileSize / UNITS_PER_TILE - view.originY) * pixelScale,
      )
    draw(
      WaveShape(
        center,
        wave.radiusAt(now) * tile,
        WIDTH_TILES * tile,
        REACH_TILES * tile,
        wave.strengthAt(now),
      )
    )
    now = withFrameNanos { it }
  }
}
