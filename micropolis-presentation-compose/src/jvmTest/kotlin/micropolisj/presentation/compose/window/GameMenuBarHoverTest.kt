package micropolisj.presentation.compose.window

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.client.menu.CommandKind
import micropolisj.presentation.client.menu.MenuCommand
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.client.menu.MenuRole
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class GameMenuBarHoverTest {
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

  private val menus =
    listOf(
      MenuGroup("Game", 'G', listOf(command("Save"))),
      MenuGroup(
        "Options",
        'O',
        listOf(
          MenuGroup("Speed", null, listOf(command("Fast"))),
          MenuGroup("Zoom", null, listOf(command("Close"))),
          command("Other"),
        ),
      ),
    )

  @Test
  fun `hovering another title switches to its menu while one is open`() {
    runComposeUiTest {
      setContent { MenuBarContent(menus, MenuBarState()) }
      onNodeWithText("Game").performClick()
      onNodeWithText("Options").performMouseInput { moveTo(center) }
      onNodeWithText("Speed").assertExists()
      onNodeWithText("Save").assertDoesNotExist()
    }
  }

  @Test
  fun `hovering a title opens nothing while all menus are closed`() {
    runComposeUiTest {
      setContent { MenuBarContent(menus, MenuBarState()) }
      onNodeWithText("Options").performMouseInput { moveTo(center) }
      onNodeWithText("Speed").assertDoesNotExist()
    }
  }

  @Test
  fun `hovering a submenu item opens its submenu`() {
    runComposeUiTest {
      setContent { MenuBarContent(menus, MenuBarState()) }
      onNodeWithText("Options").performClick()
      onNodeWithText("Speed").performMouseInput { moveTo(center) }
      onNodeWithText("Fast").assertExists()
    }
  }

  @Test
  fun `hovering another submenu item closes the open submenu`() {
    runComposeUiTest {
      setContent { MenuBarContent(menus, MenuBarState()) }
      onNodeWithText("Options").performClick()
      onNodeWithText("Speed").performMouseInput { moveTo(center) }
      onNodeWithText("Zoom").performMouseInput { moveTo(center) }
      onNodeWithText("Fast").assertDoesNotExist()
    }
  }

  @Test
  fun `hovering a command closes the open submenu`() {
    runComposeUiTest {
      setContent { MenuBarContent(menus, MenuBarState()) }
      onNodeWithText("Options").performClick()
      onNodeWithText("Speed").performMouseInput { moveTo(center) }
      onNodeWithText("Other").performMouseInput { moveTo(center) }
      onNodeWithText("Fast").assertDoesNotExist()
    }
  }
}
