package micropolisj.presentation.compose.sound

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * How the interface answers the hand with a sound. The shared building blocks call it, not the
 * screens: each runs what it does through [click] or [toggle], which lets the sound follow the
 * action. As it is, it is silent, so that tests and previews need nothing.
 */
public interface InterfaceAudio {
  /** Runs what a button, a menu entry, a tab or an entry of a list does. */
  public fun click(action: () -> Unit) {
    action()
  }

  /** Runs what a switch, a check box or a choice among options does. */
  public fun toggle(action: () -> Unit) {
    action()
  }

  public fun dialogOpened() {}

  public fun dialogClosed() {}

  /** An interface that makes no sound. */
  public object Silent : InterfaceAudio
}

/** The sounds of the interface for the composables below, silent where none are provided. */
public val LocalInterfaceAudio: ProvidableCompositionLocal<InterfaceAudio> =
  staticCompositionLocalOf {
    InterfaceAudio.Silent
  }

/** [action] as a button or a menu entry runs it, with its click. */
@Composable
internal fun clicking(action: () -> Unit): () -> Unit {
  val audio = LocalInterfaceAudio.current
  return { audio.click(action) }
}

/** [action] with its click, for one that is told what was clicked. */
@Composable
internal fun <T> clickingWith(action: (T) -> Unit): (T) -> Unit {
  val audio = LocalInterfaceAudio.current
  return { value -> audio.click { action(value) } }
}

/** [change] as a switch or a choice makes it, with its tick. */
@Composable
internal fun <T> toggling(change: (T) -> Unit): (T) -> Unit {
  val audio = LocalInterfaceAudio.current
  return { value -> audio.toggle { change(value) } }
}
