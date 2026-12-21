package micropolisj.presentation.compose.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import micropolisj.presentation.client.maplook.effect.PreviewGlow
import micropolisj.presentation.compose.effect.rememberLoopClock

/**
 * The time of the pulse of the glowing tool preview in milliseconds, which comes round at
 * `PreviewGlow.PERIOD_MILLIS`. It runs only while [isOn] and [shown] is true, so that a map without
 * a preview asks for no frame (AGENTS.md 6.8); [shown] may read state, and the clock follows it.
 * With [isReduced] it stays at 0, where the outline is steady at full strength.
 */
@Composable
internal fun rememberPreviewClock(
  shown: () -> Boolean,
  isOn: Boolean,
  isReduced: Boolean,
): State<Int> =
  rememberLoopClock(
    shown,
    isOn,
    isReduced,
    PreviewGlow.FRAMES_PER_SECOND,
    PreviewGlow.PERIOD_MILLIS,
  )
