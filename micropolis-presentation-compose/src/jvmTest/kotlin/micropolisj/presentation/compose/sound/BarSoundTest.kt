package micropolisj.presentation.compose.sound

import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.client.menu.MenuGroup
import micropolisj.presentation.compose.status.BarControl
import micropolisj.presentation.compose.status.BarSegment
import micropolisj.presentation.compose.tutorial.TutorialEndContent
import micropolisj.presentation.compose.window.MenuBarState
import micropolisj.presentation.compose.window.handle
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class BarSoundTest {
  private val audio = RecordedAudio()

  @Test
  fun `a button of the status bar clicks`() = runComposeUiTest {
    setContent { audio.Hearing { BarControl("tip", "funds", {}) { Text("$5") } } }

    onNodeWithContentDescription("funds").performClick()

    assertThat(audio.heard).containsExactly("click")
  }

  @Test
  fun `a segment of the status bar ticks`() = runComposeUiTest {
    setContent { audio.Hearing { BarSegment("Fast", selected = false, onClick = {}) {} } }

    onNodeWithContentDescription("Fast").performClick()

    assertThat(audio.heard).containsExactly("toggle")
  }

  @Test
  fun `the button that ends a tutorial clicks`() = runComposeUiTest {
    setContent { audio.Hearing { TutorialEndContent("Done", "Well done.", "Close") {} } }

    onNodeWithText("Close").performClick()

    assertThat(audio.heard).containsExactly("click")
  }

  @Test
  fun `a menu opened by the keyboard sounds as by its title`() {
    MenuBarState().handle(menuKey(Key.F10), listOf(MenuGroup("Game", 'G', listOf())), audio)

    assertThat(audio.heard).containsExactly("click")
  }
}
