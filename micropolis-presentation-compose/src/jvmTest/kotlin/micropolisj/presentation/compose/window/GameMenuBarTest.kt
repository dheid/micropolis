package micropolisj.presentation.compose.window

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.awt.event.KeyEvent as AwtKeyEvent
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.client.menu.CommandKind
import micropolisj.presentation.client.menu.MenuCommand
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.client.menu.MenuRole
import micropolisj.presentation.client.menu.MenuSeparator
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

// the factory of key events is the only way to make one without a window
@OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class)
class GameMenuBarTest {
  private val ran = mutableListOf<String>()

  private fun command(label: String, shortcut: String) =
    MenuCommand(
      label,
      null,
      Shortcut.parse(shortcut),
      CommandKind.PLAIN,
      MenuRole.ORDINARY,
      /* selected= */ false,
      /* enabled= */ true,
    ) {
      ran.add(label)
    }

  private val menus =
    listOf(
      MenuGroup("Game", 'G', listOf(command("Save", "ctrl S"), MenuSeparator())),
      MenuGroup("Options", 'O', listOf(MenuGroup("Speed", null, listOf(command("Fast", "F3"))))),
    )

  private val state = MenuBarState()

  private fun press(code: Int, ctrl: Boolean = false, alt: Boolean = false): Boolean =
    state.handle(
      KeyEvent(Key(code), KeyEventType.KeyDown, isCtrlPressed = ctrl, isAltPressed = alt),
      menus,
    )

  @Test
  fun `a command chosen from its menu runs`() {
    runComposeUiTest {
      setContent { MenuBarContent(menus, MenuBarState()) }
      onNodeWithText("Game").performClick()
      onNodeWithText("Save").performClick()
    }

    assertThat(ran).containsExactly("Save")
  }

  @Test
  fun `a command of a submenu runs`() {
    runComposeUiTest {
      setContent { MenuBarContent(menus, MenuBarState()) }
      onNodeWithText("Options").performClick()
      onNodeWithText("Speed").performClick()
      onNodeWithText("Fast").performClick()
    }

    assertThat(ran).containsExactly("Fast")
  }

  @Test
  fun `the shortcut of a command runs it`() {
    press(AwtKeyEvent.VK_S, ctrl = true)

    assertThat(ran).containsExactly("Save")
  }

  @Test
  fun `alt and the mnemonic open a menu`() {
    press(AwtKeyEvent.VK_O, alt = true)

    assertThat(state.opened).isEqualTo(1)
  }

  @Test
  fun `F10 opens the first menu`() {
    press(AwtKeyEvent.VK_F10)

    assertThat(state.opened).isZero()
  }

  @Test
  fun `a key of no menu is left to others`() {
    assertThat(press(AwtKeyEvent.VK_Q, ctrl = true)).isFalse()
  }
}
