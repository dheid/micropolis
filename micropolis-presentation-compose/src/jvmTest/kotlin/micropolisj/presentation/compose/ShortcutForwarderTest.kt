package micropolisj.presentation.compose

import java.awt.event.InputEvent
import java.awt.event.KeyEvent
import javax.swing.JPanel
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class ShortcutForwarderTest {
  private val panel = JPanel()
  private val inside = JPanel().also { panel.add(it) }
  private val outside = JPanel()
  private val forwarded = mutableListOf<KeyEvent>()
  private val forwarder = ShortcutForwarder(panel) { event -> forwarded.add(event) }

  private fun press(source: JPanel, keyCode: Int, modifiers: Int = 0): KeyEvent =
    KeyEvent(source, KeyEvent.KEY_PRESSED, 0L, modifiers, keyCode, KeyEvent.CHAR_UNDEFINED)

  @Test
  fun forwardsAControlShortcutFromInsideThePanel() {
    val event = press(inside, KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK)

    forwarder.postProcessKeyEvent(event)

    assertThat(forwarded).containsExactly(event)
  }

  @Test
  fun forwardsAFunctionKey() {
    val event = press(inside, KeyEvent.VK_F5)

    forwarder.postProcessKeyEvent(event)

    assertThat(forwarded).containsExactly(event)
  }

  @Test
  fun leavesPlainLettersToTheComposable() {
    forwarder.postProcessKeyEvent(press(inside, KeyEvent.VK_N))

    assertThat(forwarded).isEmpty()
  }

  @Test
  fun ignoresKeysOutsideThePanel() {
    forwarder.postProcessKeyEvent(press(outside, KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK))

    assertThat(forwarded).isEmpty()
  }

  @Test
  fun ignoresKeysThatAreAlreadyConsumed() {
    val event = press(inside, KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK)
    event.consume()

    forwarder.postProcessKeyEvent(event)

    assertThat(forwarded).isEmpty()
  }

  @Test
  fun ignoresReleasedKeys() {
    val event =
      KeyEvent(inside, KeyEvent.KEY_RELEASED, 0L, InputEvent.CTRL_DOWN_MASK, KeyEvent.VK_N, 'n')

    forwarder.postProcessKeyEvent(event)

    assertThat(forwarded).isEmpty()
  }

  @Test
  fun leavesTheEventToTheOtherProcessors() {
    val event = press(inside, KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK)

    assertThat(forwarder.postProcessKeyEvent(event)).isFalse()
  }
}
