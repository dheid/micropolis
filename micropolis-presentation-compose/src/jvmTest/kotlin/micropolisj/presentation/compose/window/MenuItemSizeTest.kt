package micropolisj.presentation.compose.window

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.menu.CommandKind
import micropolisj.presentation.client.menu.MenuCommand
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.client.menu.MenuRole
import org.junit.jupiter.api.Test

/** The items of the menus are as compact as those of desktop menus, not 48 dp touch rows. */
@OptIn(ExperimentalTestApi::class)
class MenuItemSizeTest {
  private fun command(label: String, kind: CommandKind) =
    MenuCommand(label, null, null, kind, MenuRole.ORDINARY, false, true) {}

  private val menus =
    listOf(
      MenuGroup(
        "Options",
        'O',
        listOf(
          command("Sound", CommandKind.CHECK),
          MenuGroup("Speed", null, listOf(command("Fast", CommandKind.RADIO))),
        ),
      )
    )

  @Test
  fun aCommandIsOneControlHigh() = runComposeUiTest {
    setContent { MenuBarContent(menus, MenuBarState()) }
    onNodeWithText("Options").performClick()

    onNodeWithText("Sound").assertHeightIsEqualTo(32.dp)
  }

  @Test
  fun aSubmenuIsOneControlHigh() = runComposeUiTest {
    setContent { MenuBarContent(menus, MenuBarState()) }
    onNodeWithText("Options").performClick()

    onNodeWithText("Speed").assertHeightIsEqualTo(32.dp)
  }
}
