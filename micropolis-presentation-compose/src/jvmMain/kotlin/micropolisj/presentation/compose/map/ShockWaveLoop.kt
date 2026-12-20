package micropolisj.presentation.compose.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import micropolisj.presentation.client.maplook.ShockWave
import micropolisj.presentation.compose.effect.WaveShape

private const val WAVE_MILLIS = 600

/** The largest radius of the wave, half the width of its ring and its reach, in tiles. */
private const val WAVE_TILES = 7f

private const val WIDTH_TILES = 0.6f
private const val REACH_TILES = 0.4f

/**
 * Sends a shock wave over the map of [state] for every explosion on [layer]. It asks for frames
 * only while a wave runs, and for none while the waves are switched off, the player asked for less
 * motion or no [gpu] draws.
 */
@Composable
internal fun ShockWaveLoop(
  state: CityMapState,
  layer: MapLayer,
  gpu: Boolean,
  pixelScale: Float,
) {
  val isOn = state.shockWaves && !state.isMotionReduced && gpu
  LaunchedEffect(state, layer, isOn, pixelScale) {
    if (!isOn) return@LaunchedEffect
    snapshotFlow { layer.explosions.version }
      .drop(1)
      // a new explosion starts the wave anew
      .collectLatest { runWave(state, layer.explosions, pixelScale) }
  }
}

private suspend fun runWave(state: CityMapState, explosions: MapExplosions, pixelScale: Float) {
  val wave = ShockWave(WAVE_MILLIS, WAVE_TILES)
  val place = explosions.last
  var now = withFrameNanos { it }
  wave.start(now)
  try {
    while (wave.isRunning(now)) {
      // read for every frame, so that the wave follows the scrolling and the zoom
      val view = state.view
      val tile = view.tileSize * pixelScale
      val center =
        Offset(
          (place.x * view.tileSize / SHEET_TILE - view.originX) * pixelScale,
          (place.y * view.tileSize / SHEET_TILE - view.originY) * pixelScale,
        )
      state.shockWave.shape =
        WaveShape(
          center,
          wave.radiusAt(now) * tile,
          WIDTH_TILES * tile,
          REACH_TILES * tile,
          wave.strengthAt(now),
        )
      state.showShockWave(true)
      now = withFrameNanos { it }
    }
  } finally {
    state.showShockWave(false)
  }
}
