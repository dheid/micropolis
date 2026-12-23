package micropolisj.presentation.compose.light

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.maplook.light.DayLight
import micropolisj.presentation.client.maplook.light.DayPhase
import micropolisj.presentation.client.maplook.light.LightMix
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.map.tile.TileAtlas

/**
 * The tiles of the game in the light of each phase of the day. Each atlas is built once, by the
 * thread that asks first; another one that asks meanwhile waits for it.
 */
internal class LightAtlases(private val build: (DayPhase) -> TileAtlas) {
  constructor(
    frames: TileFrames,
    sheets: TileSheets,
    withoutCars: Boolean,
  ) : this({ phase -> TileAtlas(frames, sheets, DayLight.tintOf(phase), withoutCars) })

  // one lock for each phase, so that drawing never waits for the atlas of another one
  private val atlases = DayPhase.entries.associateWith { phase -> lazy { build(phase) } }

  /** The atlas of [phase], built now if it is not there yet. */
  fun of(phase: DayPhase): TileAtlas = atlases.getValue(phase).value

  /**
   * Builds the atlases that are missing, that of [first] and then those of the phases that follow
   * it, the order in which the map needs them. It stops between two of them when cancelled.
   */
  suspend fun prepare(first: DayPhase) {
    val phases = DayPhase.entries
    for (step in phases.indices) {
      coroutineContext.ensureActive()
      of(phases[(first.ordinal + step) % phases.size])
    }
  }
}

/** Where the atlases are built ahead of time, away from the UI thread. */
internal val LocalLightAtlasDispatcher =
  staticCompositionLocalOf<CoroutineDispatcher> { Dispatchers.Default }

/**
 * Builds the [atlases] in the background once the map shows a [light] of the day, so that no frame
 * has to build the atlas of a new phase. It holds no layer of the map, only the atlases.
 */
@Composable
internal fun PrepareLightAtlases(atlases: LightAtlases, light: () -> LightMix?) {
  val dispatcher = LocalLightAtlasDispatcher.current
  val currentLight by rememberUpdatedState(light)
  // derived, because the light changes all day and only whether there is one matters here
  val isLit by remember { derivedStateOf { currentLight() != null } }
  LaunchedEffect(atlases, isLit) {
    val mix = currentLight() ?: return@LaunchedEffect
    withContext(dispatcher) { atlases.prepare(mix.from) }
  }
}
