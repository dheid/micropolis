package micropolisj.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

/**
 * Tells [rememberModelState] when to read its model again although the model did not change: the
 * value differs after the models were told to format their texts anew, which is when the language
 * changed.
 */
public val LocalModelReading: ProvidableCompositionLocal<Any?> = compositionLocalOf { null }

/**
 * The value that [read] takes from [model], kept up to date while the composable is in the
 * composition. [attach] subscribes the given callback to the model's listener interface and returns
 * what unsubscribes it again; the callback reads the value anew. The listener is removed when the
 * composable leaves the composition and when [model] is replaced, so that a discarded model is not
 * kept alive. It is read again, and subscribed anew, when [LocalModelReading] changes.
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
  val reading = LocalModelReading.current
  val state = remember(model, reading) { mutableStateOf(read(model)) }
  DisposableEffect(model, reading) {
    val detach = attach(model) { state.value = read(model) }
    // the model may have changed between the composition and the subscription
    state.value = read(model)
    onDispose(detach)
  }
  return state
}
