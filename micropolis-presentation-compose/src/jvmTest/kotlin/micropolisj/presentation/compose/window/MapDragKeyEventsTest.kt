package micropolisj.presentation.compose.window

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import micropolisj.presentation.client.keys.MapDragKey
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

// the factory of key events is the only way to make one without a window
@OptIn(InternalComposeUiApi::class)
class MapDragKeyEventsTest {
  private val space = MapDragKey { true }

  private fun send(key: Key, type: KeyEventType, character: Char = ' '): Boolean =
    space.handle(KeyEvent(key, type, codePoint = character.code))

  @Test
  fun `pressing Space over the map takes it`() {
    assertThat(send(Key.Spacebar, KeyEventType.KeyDown)).isTrue()
  }

  @Test
  fun `releasing the held Space takes it`() {
    send(Key.Spacebar, KeyEventType.KeyDown)

    assertThat(send(Key.Spacebar, KeyEventType.KeyUp)).isTrue()
  }

  @Test
  fun `a typed space is taken while Space drags the map`() {
    send(Key.Spacebar, KeyEventType.KeyDown)

    assertThat(send(Key.Unknown, KeyEventType.Unknown)).isTrue()
  }

  @Test
  fun `other keys are left to the window`() {
    assertThat(send(Key.P, KeyEventType.KeyDown, 'p')).isFalse()
  }
}
