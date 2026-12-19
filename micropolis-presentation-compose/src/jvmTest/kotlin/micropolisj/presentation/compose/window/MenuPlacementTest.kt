package micropolisj.presentation.compose.window

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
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

/** Menus open right below their title, and submenus beside their item, as on the desktop. */
@OptIn(ExperimentalTestApi::class)
class MenuPlacementTest {
  private fun command(label: String) =
    MenuCommand(label, null, null, CommandKind.PLAIN, MenuRole.ORDINARY, false, true) {}

  private val menus =
    listOf(
      MenuGroup(
        "Options",
        'O',
        listOf(MenuGroup("Difficulty", null, listOf(command("Easy"))), command("Sound")),
      )
    )

  private fun ComposeUiTest.bounds(text: String) =
    onNodeWithText(text).fetchSemanticsNode().boundsInWindow

  @Test
  fun opensTheMenuRightBelowItsTitle() = runComposeUiTest {
    setContent { MenuBarContent(menus, MenuBarState()) }
    onNodeWithText("Options").performClick()

    // only the padding at the top of the menu lies between the title and the first item
    assertThat(bounds("Difficulty").top - bounds("Options").bottom).isLessThanOrEqualTo(8f)
  }

  @Test
  fun opensASubmenuBesideItsItem() = runComposeUiTest {
    setContent { MenuBarContent(menus, MenuBarState()) }
    onNodeWithText("Options").performClick()
    onNodeWithText("Difficulty").performClick()

    assertThat(bounds("Easy").top).isEqualTo(bounds("Difficulty").top)
  }

  @Test
  fun opensASubmenuByTheRightArrow() = runComposeUiTest {
    setContent { MenuBarContent(menus, MenuBarState()) }
    onNodeWithText("Options").performClick()
    onNodeWithText("Difficulty").performKeyInput {
      pressKey(Key.DirectionDown)
      pressKey(Key.DirectionRight)
    }

    onNodeWithText("Easy").assertExists()
  }
}
