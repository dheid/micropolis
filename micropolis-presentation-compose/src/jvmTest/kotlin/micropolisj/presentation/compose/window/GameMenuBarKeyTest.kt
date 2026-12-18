package micropolisj.presentation.compose.window

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.client.menu.CommandKind
import micropolisj.presentation.client.menu.MenuCommand
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.client.menu.MenuRole
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The keys of an open menu. */
@OptIn(ExperimentalTestApi::class)
class GameMenuBarKeyTest {
  private fun command(label: String) =
    MenuCommand(
      label,
      null,
      null,
      CommandKind.PLAIN,
      MenuRole.ORDINARY,
      /* selected= */ false,
      /* enabled= */ true,
    ) {}

  @Test
  fun `escape closes a menu after the arrow keys moved in it`() = runComposeUiTest {
    val state = MenuBarState()
    val menus = listOf(MenuGroup("Game", 'G', listOf(command("New"), command("Load"))))
    setContent { MenuBarContent(menus, state) }
    onNodeWithText("Game").performClick()
    onNodeWithText("New").performKeyInput { pressKey(Key.DirectionDown) }

    onNodeWithText("New").performKeyInput { pressKey(Key.Escape) }

    assertThat(state.opened).isNull()
  }
}
