package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

/**
 * The value that [read] takes from [model], kept up to date while the composable is in the
 * composition. [attach] subscribes the given callback to the model's listener interface and returns
 * what unsubscribes it again; the callback reads the value anew. The listener is removed when the
 * composable leaves the composition and when [model] is replaced, so that a discarded model is not
 * kept alive.
 *
 * Call it, and let the model call back, on the UI thread only: that is the event dispatch thread,
 * where the engine delivers its events (AGENTS.md 6.3) and where `ComposePanel` composes.
 */
@Composable
public fun <M : Any, T> rememberModelState(
  model: M,
  read: (M) -> T,
  attach: (M, () -> Unit) -> (() -> Unit),
): State<T> {
  val state = remember(model) { mutableStateOf(read(model)) }
  DisposableEffect(model) {
    val detach = attach(model) { state.value = read(model) }
    // the model may have changed between the composition and the subscription
    state.value = read(model)
    onDispose(detach)
  }
  return state
}
