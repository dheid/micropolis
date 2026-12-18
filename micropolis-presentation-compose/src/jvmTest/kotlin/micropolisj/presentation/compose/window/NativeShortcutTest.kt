package micropolisj.presentation.compose.window

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import micropolisj.presentation.client.keys.Shortcut
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The shortcuts of the macOS menu bar, which take the Command key where others take Ctrl. */
class NativeShortcutTest {
  @Test
  fun `ctrl becomes the command key`() {
    assertThat(nativeShortcut(Shortcut.parse("ctrl S"))).isEqualTo(KeyShortcut(Key.S, meta = true))
  }

  @Test
  fun `shift and alt stay`() {
    assertThat(nativeShortcut(Shortcut.parse("ctrl shift alt S")))
      .isEqualTo(KeyShortcut(Key.S, meta = true, shift = true, alt = true))
  }

  @Test
  fun `a key without ctrl stays with the game, so that it does not run twice`() {
    assertThat(nativeShortcut(Shortcut.parse("PLUS"))).isNull()
  }
}
