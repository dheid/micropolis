package micropolisj.presentation.compose.window

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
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
  fun `a menu shortcut has the modifiers of the bundle`() {
    assertThat(menuShortcut(Shortcut.parse("ctrl shift S")))
      .isEqualTo(KeyShortcut(Key(KeyEvent.VK_S), ctrl = true, shift = true))
  }

  @Test
  fun `no shortcut means no menu shortcut`() {
    assertThat(menuShortcut(null)).isNull()
  }
}
