package micropolisj.presentation.compose.window

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import micropolisj.presentation.client.photo.PhotoMode
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Escape leaves photo mode, so that it can be left with the keyboard alone. */
// the factory of key events is the only way to make one without a window
@OptIn(InternalComposeUiApi::class)
class PhotoKeysTest {
  private val mode = PhotoMode().also { it.enter() }

  private fun escape(type: KeyEventType = KeyEventType.KeyDown) = KeyEvent(Key.Escape, type)

  @Test
  fun `leaves photo mode on Escape`() {
    mode.handle(escape())

    assertThat(mode.isActive).isFalse()
  }

  @Test
  fun `uses up the Escape key while the mode is on`() {
    assertThat(mode.handle(escape())).isTrue()
  }

  @Test
  fun `leaves Escape to others while the mode is off`() {
    mode.leave()

    assertThat(mode.handle(escape())).isFalse()
  }

  @Test
  fun `waits for the key to go down`() {
    mode.handle(escape(KeyEventType.KeyUp))

    assertThat(mode.isActive).isTrue()
  }

  @Test
  fun `ignores other keys`() {
    mode.handle(KeyEvent(Key.Enter, KeyEventType.KeyDown))

    assertThat(mode.isActive).isTrue()
  }
}
