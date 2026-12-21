package micropolisj.presentation.compose.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import micropolisj.presentation.client.maplook.effect.HeatHaze
import micropolisj.presentation.compose.effect.rememberLoopClock
import org.jetbrains.skia.Image

/**
 * Keeps the look of [haze] up to date while the effect is [isOn] and [isHot] (a hot tile is in
 * view), and tells [show] whether the haze belongs among the effects of the map. The ripples run at
 * `HeatHaze.HAZE_FRAMES_PER_SECOND` frames a second, only then, so a view without heat, a paused
 * game, a hidden window and a map without a GPU ask for no frame (AGENTS.md 6.8); with [isReduced]
 * there is no haze at all. [isHot] and [lookOf] (the look for a heat picture and a time) may read
 * state, and the haze follows it, so that it moves with the scrolling and the zoom.
 */
@Composable
internal fun HeatHazeLoop(
  haze: HeatHazeEffect,
  heat: HeatPicture,
  isOn: Boolean,
  isReduced: Boolean,
  isHot: () -> Boolean,
  lookOf: (heat: Image, millis: Int) -> HazeLook,
  show: (Boolean) -> Unit,
) {
  val millis =
    rememberLoopClock(
      isHot,
      isOn,
      isReduced,
      HeatHaze.HAZE_FRAMES_PER_SECOND,
      HeatHaze.RIPPLE_MILLIS,
    )
  // the loop outlives a change of city, which must not stay alive in an old lambda
  val hot by rememberUpdatedState(isHot)
  val place by rememberUpdatedState(lookOf)
  LaunchedEffect(haze, heat, isOn, isReduced) {
    if (!isOn || isReduced) {
      show(false)
      return@LaunchedEffect
    }
    try {
      snapshotFlow { if (hot()) place(heat.picture(), millis.value) else null }
        .collect { look ->
          if (look != null) haze.look = look
          show(look != null)
        }
    } finally {
      show(false)
    }
  }
}
