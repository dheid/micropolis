package micropolisj.presentation.compose.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.withFrameNanos
import micropolisj.presentation.client.maplook.effect.ViewGlider
import micropolisj.presentation.compose.rememberModelState

private const val NANOS_PER_MILLI = 1_000_000L

/**
 * Lets [glider] glide while [isOn] and draws its frames: one for every frame of the screen from the
 * request of a glide until the view reaches its target, and none after that (AGENTS.md 6.8).
 */
@Composable
internal fun ViewGlideLoop(glider: ViewGlider, isOn: Boolean) {
  SideEffect { glider.setGliding(isOn) }
  val requests =
    rememberModelState(
      glider,
      read = { it.requests },
      attach = { model, changed ->
        val stop = model.subscribe(changed)
        val detach: () -> Unit = { stop.run() }
        detach
      },
    )
  // a new request starts the loop anew, which carries on from the view as it is
  LaunchedEffect(glider, requests.value) {
    while (glider.isMoving) {
      withFrameNanos { now -> glider.frame(now / NANOS_PER_MILLI) }
    }
  }
}
