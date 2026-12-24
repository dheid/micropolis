package micropolisj.presentation.compose.sound

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.presentation.client.keys.Shortcut
import micropolisj.presentation.client.menu.CommandKind
import micropolisj.presentation.client.menu.MenuCommand
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.client.menu.MenuRole
import micropolisj.presentation.compose.choice.ChoiceList
import micropolisj.presentation.compose.newcity.SelectableList
import micropolisj.presentation.compose.newcity.SelectableRow
import micropolisj.presentation.compose.settings.SectionList
import micropolisj.presentation.compose.window.MenuBarContent
import micropolisj.presentation.compose.window.MenuBarState
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ListSoundTest {
  private val audio = RecordedAudio()

  @Test
  fun `an entry of a choice list clicks`() = runComposeUiTest {
    setContent {
      audio.Hearing { ChoiceList(listOf("a", "b"), 0, "maps", 200.dp, {}, {}) }
    }

    onNodeWithText("b").performClick()

    assertThat(audio.heard).containsExactly("click")
  }

  private fun ComposeUiTest.showCities() = setContent {
    audio.Hearing {
      SelectableList(2, selected = 0, onSelect = {}) { index, modifier: Modifier ->
        SelectableRow(index == 0, modifier, onSelect = {}, onActivate = {}) { Text("city $index") }
      }
    }
  }

  @Test
  fun `an entry of a selectable list clicks`() = runComposeUiTest {
    showCities()

    onNodeWithText("city 1").performClick()
    waitForIdle()
    mainClock.advanceTimeBy(1_000)

    assertThat(audio.heard).containsExactly("click")
  }

  @Test
  fun `the arrow keys of a selectable list sound as its click`() = runComposeUiTest {
    showCities()

    onNodeWithText("city 0").requestFocus()
    onNodeWithText("city 0").performKeyInput { pressKey(Key.DirectionDown) }

    assertThat(audio.heard).containsExactly("click")
  }

  @Test
  fun `a section of the settings clicks`() = runComposeUiTest {
    setContent { audio.Hearing { SectionList("sections", listOf("Game", "Audio"), 0) {} } }

    onNodeWithText("Audio").performClick()

    assertThat(audio.heard).containsExactly("click")
  }

  private val menus =
    listOf(
      MenuGroup(
        "Game",
        'G',
        listOf(
          MenuCommand(
            "Save",
            null,
            Shortcut.parse("ctrl S"),
            CommandKind.PLAIN,
            MenuRole.ORDINARY,
            /* selected= */ false,
            /* enabled= */ true,
          ) {
            audio.heard.add("saved")
          }
        ),
      )
    )

  @Test
  fun `a menu title and a menu entry click`() = runComposeUiTest {
    setContent { audio.Hearing { MenuBarContent(menus, MenuBarState()) } }

    onNodeWithText("Game").performClick()
    onNodeWithText("Save").performClick()

    assertThat(audio.heard).containsExactly("click", "saved", "click")
  }
}
