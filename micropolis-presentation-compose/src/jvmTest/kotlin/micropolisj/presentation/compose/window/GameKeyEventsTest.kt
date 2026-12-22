package micropolisj.presentation.compose.window

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import java.awt.event.KeyEvent as AwtKeyEvent
import micropolisj.gameplay.tool.MicropolisTool
import micropolisj.presentation.client.keys.ContentKeys
import micropolisj.presentation.client.keys.GameKeys
import micropolisj.presentation.client.keys.ToolKeys
import micropolisj.presentation.client.secret.Secret
import micropolisj.presentation.client.secret.SecretFinder
import micropolisj.presentation.client.tool.ToolSelection
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val UNKNOWN_KEY = 0xFFFFF

// the factory of key events is the only way to make one without a window
@OptIn(InternalComposeUiApi::class)
class GameKeyEventsTest {
  private val found = mutableListOf<Secret>()
  private val zoomed = mutableListOf<Int>()
  private val tools =
    object : ToolSelection {
      var tool: MicropolisTool? = null

      override fun selected(): MicropolisTool? = tool

      override fun select(tool: MicropolisTool?) {
        this.tool = tool
      }

      override fun offers(tool: MicropolisTool): Boolean = true
    }
  private val keys =
    GameKeys(
      ToolKeys(tools),
      ContentKeys({ zoomed.add(it) }, {}, {}, {}),
      SecretFinder({ found.add(it) }, {}),
    )

  private fun press(code: Int, character: Char = ' ', meta: Boolean = false): Boolean =
    keys.handle(
      KeyEvent(
        Key(code),
        KeyEventType.KeyDown,
        codePoint = character.code,
        isMetaPressed = meta,
      )
    )

  private fun release(code: Int): Boolean =
    keys.handle(KeyEvent(Key(code), KeyEventType.KeyUp, codePoint = 0))

  @Test
  fun `a held tool key takes up its tool`() {
    press(AwtKeyEvent.VK_R, 'r')

    assertThat(tools.tool).isEqualTo(MicropolisTool.ROADS)
  }

  @Test
  fun `the release of the key puts the tool down`() {
    press(AwtKeyEvent.VK_R, 'r')
    release(AwtKeyEvent.VK_R)

    assertThat(tools.tool).isNull()
  }

  @Test
  fun `a tool key is used`() {
    assertThat(press(AwtKeyEvent.VK_R, 'r')).isTrue()
  }

  @Test
  fun `a key of the window zooms`() {
    press(AwtKeyEvent.VK_MINUS, '-')

    assertThat(zoomed).containsExactly(-1)
  }

  @Test
  fun `the typed word finds the secret`() {
    "fund".forEach { press(AwtKeyEvent.getExtendedKeyCodeForChar(it.code), it) }

    assertThat(found).containsExactly(Secret.FUND_WORD)
  }

  @Test
  fun `a key with the meta key held belongs to the system`() {
    assertThat(press(AwtKeyEvent.VK_R, 'r', meta = true)).isFalse()
  }

  @Test
  fun `a key without a name is left alone`() {
    assertThat(press(UNKNOWN_KEY)).isFalse()
  }
}
