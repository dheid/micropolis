package micropolisj.presentation.compose.sound

import micropolisj.presentation.client.audio.InterfaceSounds

/** The sounds of the interface as the game plays them, which [sounds] chooses. */
public class PlayedInterfaceAudio(private val sounds: InterfaceSounds) : InterfaceAudio {
  override fun click(action: () -> Unit) {
    sounds.click(action)
  }

  override fun toggle(action: () -> Unit) {
    sounds.toggle(action)
  }

  override fun dialogOpened() {
    sounds.dialogOpened()
  }

  override fun dialogClosed() {
    sounds.dialogClosed()
  }
}
