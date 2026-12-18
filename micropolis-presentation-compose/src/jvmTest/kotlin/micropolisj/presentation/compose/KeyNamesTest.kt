package micropolisj.presentation.compose

import androidx.compose.ui.input.key.Key
import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import micropolisj.presentation.client.keys.Shortcut
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class KeyNamesTest {
  @Test
  fun `the letter of the bundle is the key of that letter`() {
    assertThat(composeKey("N")).isEqualTo(Key(KeyEvent.VK_N))
  }

  @Test
  fun `the number pad keys have names of their own`() {
    assertThat(composeKey("NUMPAD3")).isEqualTo(Key(KeyEvent.VK_NUMPAD3))
  }

  @Test
  fun `a name that AWT does not know is no key`() {
    assertThat(composeKey("NOSUCHKEY")).isNull()
  }

  @Test
  fun `a key is named as in the bundle`() {
    assertThat(keyName(Key(KeyEvent.VK_COMMA))).isEqualTo("COMMA")
  }

  @Test
  fun `a shortcut is shown with its modifiers before its key`() {
    assertThat(shortcutText(Shortcut.parse("ctrl shift S")))
      .isEqualTo(
        InputEvent.getModifiersExText(InputEvent.CTRL_DOWN_MASK or InputEvent.SHIFT_DOWN_MASK) +
          "+S"
      )
  }

  @Test
  fun `a shortcut of a key that AWT does not know is not shown`() {
    assertThat(shortcutText(Shortcut.parse("NOSUCHKEY"))).isNull()
  }
}
