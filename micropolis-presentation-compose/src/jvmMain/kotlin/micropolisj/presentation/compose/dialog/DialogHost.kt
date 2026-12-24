package micropolisj.presentation.compose.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionStage
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.sound.InterfaceAudio
import micropolisj.presentation.compose.sound.LocalInterfaceAudio

/**
 * An open dialog: its title, what it shows and what its close button does; its window takes the
 * size of what it shows ([Dialogs]). [answer] closes it with an answer, which [answered] hands on.
 */
public class OpenDialog<T>
internal constructor(
  public val title: String,
  private val host: DialogHost,
  private val closing: OpenDialog<T>.() -> Unit,
  private val show: @Composable (answer: (T) -> Unit) -> Unit,
) {
  private val result = CompletableFuture<T>()

  /** Completes with the answer once the dialog is closed. */
  public val answered: CompletionStage<T>
    get() = result.minimalCompletionStage()

  /** Closes the dialog and hands [value] to the one who asked, unless it was answered before. */
  public fun answer(value: T) {
    if (host.close(this)) {
      result.complete(value)
    }
  }

  /** What the close button of the window does. */
  public fun closeRequested() {
    closing()
  }

  /** The content of the dialog. */
  @Composable
  public fun Content() {
    CompositionLocalProvider(
      LocalGpuRendering provides host.gpuRendering,
      LocalInterfaceAudio provides host.audio,
    ) {
      show(::answer)
    }
  }
}

/**
 * The dialogs the game shows on top of its window, as state that the application draws: a question
 * opens a dialog and returns its answer later, so nothing waits for the player.
 */
public class DialogHost {
  internal val open = mutableStateListOf<OpenDialog<*>>()

  /** Whether the game draws with a GPU, which the dialogs show where an effect needs one. */
  public var gpuRendering: Boolean by mutableStateOf(false)

  /**
   * Opens a dialog titled [title] that shows [content], which gets the function that answers it.
   * Its close button answers [closed].
   */
  /** How the dialogs and what they show sound. */
  public var audio: InterfaceAudio by mutableStateOf(InterfaceAudio.Silent)

  public fun <T> ask(
    title: String,
    closed: T,
    content: @Composable (answer: (T) -> Unit) -> Unit,
  ): CompletionStage<T> = open(title, { answer(closed) }, content).answered

  /**
   * Opens a dialog titled [title] that shows [content]; its close button runs [closing], which may
   * answer it. The dialog is returned, so that others can answer it too.
   */
  public fun <T> open(
    title: String,
    closing: OpenDialog<T>.() -> Unit,
    content: @Composable (answer: (T) -> Unit) -> Unit,
  ): OpenDialog<T> {
    val dialog = OpenDialog(title, this, closing, content)
    open.add(dialog)
    audio.dialogOpened()
    return dialog
  }

  /** The open dialogs, the newest last. */
  public fun dialogs(): List<OpenDialog<*>> = open

  internal fun close(dialog: OpenDialog<*>): Boolean {
    val removed = open.remove(dialog)
    if (removed) audio.dialogClosed()
    return removed
  }
}
