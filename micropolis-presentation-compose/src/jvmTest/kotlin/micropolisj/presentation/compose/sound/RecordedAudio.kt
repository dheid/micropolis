package micropolisj.presentation.compose.sound

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme

/** Writes down what is heard, instead of playing it. */
internal class RecordedAudio : InterfaceAudio {
  val heard = mutableListOf<String>()

  override fun click(action: () -> Unit) {
    action()
    heard.add("click")
  }

  override fun toggle(action: () -> Unit) {
    action()
    heard.add("toggle")
  }

  override fun dialogOpened() {
    heard.add("opened")
  }

  override fun dialogClosed() {
    heard.add("closed")
  }

  /** The [content] in the light theme, heard by this. */
  @Composable
  fun Hearing(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalInterfaceAudio provides this) {
      MicropolisTheme(InterfaceTheme.LIGHT, content)
    }
  }
}
