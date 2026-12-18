package micropolisj.presentation.compose

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import java.awt.event.KeyEvent as AwtKeyEvent
import micropolisj.presentation.client.keys.Shortcut
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(InternalComposeUiApi::class)
class ShortcutMatchTest {
  private fun press(code: Int, shift: Boolean = false, meta: Boolean = false): KeyEvent =
    KeyEvent(Key(code), KeyEventType.KeyDown, isShiftPressed = shift, isMetaPressed = meta)

  @Test
  fun `the key with the modifiers of the shortcut matches it`() {
    assertThat(Shortcut.parse("shift KP_LEFT").matches(press(AwtKeyEvent.VK_KP_LEFT, shift = true)))
      .isTrue()
  }

  @Test
  fun `the key without the modifier of the shortcut does not match it`() {
    assertThat(Shortcut.parse("shift LEFT").matches(press(AwtKeyEvent.VK_LEFT))).isFalse()
  }

  @Test
  fun `the key with the meta key held does not match`() {
    assertThat(Shortcut.parse("LEFT").matches(press(AwtKeyEvent.VK_LEFT, meta = true))).isFalse()
  }

  @Test
  fun `another key does not match`() {
    assertThat(Shortcut.parse("LEFT").matches(press(AwtKeyEvent.VK_RIGHT))).isFalse()
  }
}
