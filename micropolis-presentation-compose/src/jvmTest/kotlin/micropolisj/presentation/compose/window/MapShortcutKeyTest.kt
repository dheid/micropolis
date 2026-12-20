package micropolisj.presentation.compose.window

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeysDown
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.client.menu.CommandKind
import micropolisj.presentation.client.menu.MenuCommand
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.client.menu.MenuRole
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The overlays take Alt, Shift and a digit, which no menu mnemonic may swallow. */
@OptIn(ExperimentalTestApi::class)
class MapShortcutKeyTest {
  @Test
  fun `alt shift and a digit run the command of their shortcut`() = runComposeUiTest {
    var runs = 0
    val overlay =
      MenuCommand(
        "Population Density",
        null,
        Shortcut.parse("alt shift 1"),
        CommandKind.RADIO,
        MenuRole.ORDINARY,
        /* selected= */ false,
        /* enabled= */ true,
      ) {
        runs++
      }
    val menus = listOf(MenuGroup("View", 'V', listOf(overlay)))
    val state = MenuBarState()
    val focus = FocusRequester()
    setContent {
      Box(
        Modifier.size(100.dp)
          .testTag("window")
          .onKeyEvent { state.handle(it, menus) }
          .focusRequester(focus)
          .focusable()
      )
    }
    runOnIdle { focus.requestFocus() }

    onNodeWithTag("window").performKeyInput {
      withKeysDown(listOf(Key.AltLeft, Key.ShiftLeft)) { pressKey(Key.One) }
    }

    assertThat(runs).isEqualTo(1)
  }
}
