package micropolisj.presentation.compose.sound

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.compose.choice.SegmentedChoice
import micropolisj.presentation.compose.settings.ActionRow
import micropolisj.presentation.compose.settings.DropdownRow
import micropolisj.presentation.compose.settings.SwitchRow
import micropolisj.presentation.compose.tools.ToolChoice
import micropolisj.presentation.compose.tools.ToolPaletteContent
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ControlSoundTest {
  private val audio = RecordedAudio()

  @Test
  fun `a switch ticks`() = runComposeUiTest {
    setContent { audio.Hearing { SwitchRow("settings.undo", checked = false) {} } }

    onNodeWithText("Undo", substring = true).performClick()

    assertThat(audio.heard).containsExactly("toggle")
  }

  @Test
  fun `nothing is heard while the pointer only moves`() = runComposeUiTest {
    setContent { audio.Hearing { SwitchRow("settings.undo", checked = false) {} } }

    onNodeWithText("Undo", substring = true).performMouseInput {
      moveTo(center)
      moveBy(center / 4f)
    }

    assertThat(audio.heard).isEmpty()
  }

  @Test
  fun `a segmented choice ticks`() = runComposeUiTest {
    setContent { audio.Hearing { SegmentedChoice(listOf("a", "b"), "a", { it }, "c") {} } }

    onNodeWithText("b").performClick()

    assertThat(audio.heard).containsExactly("toggle")
  }

  @Test
  fun `the arrow keys of a segmented choice sound as its click`() = runComposeUiTest {
    setContent { audio.Hearing { SegmentedChoice(listOf("a", "b"), "a", { it }, "c") {} } }

    onNodeWithText("a").requestFocus()
    onNodeWithText("a").performKeyInput { pressKey(Key.DirectionRight) }

    assertThat(audio.heard).containsExactly("toggle")
  }

  @Test
  fun `a button of a settings row clicks`() = runComposeUiTest {
    setContent { audio.Hearing { ActionRow("settings.show_hints_again", pending = null) {} } }

    onNodeWithText("Hints", substring = true).performClick()

    assertThat(audio.heard).containsExactly("click")
  }

  @Test
  fun `a drop-down button and its entry click`() = runComposeUiTest {
    setContent {
      audio.Hearing { DropdownRow("settings.theme", "a", listOf("a", "b"), { it }) {} }
    }

    onNodeWithText("▾").performClick()
    onNodeWithText("b").performClick()

    assertThat(audio.heard).containsExactly("click", "click")
  }

  @Test
  fun `a button of the tool palette clicks`() = runComposeUiTest {
    val tool = ToolChoice("Wire", "Wire", ImageBitmap(48, 48), ImageBitmap(48, 48), false) {}
    setContent { audio.Hearing { ToolPaletteContent(listOf(listOf(tool)), "", "") } }

    onNodeWithContentDescription("Wire").performClick()

    assertThat(audio.heard).containsExactly("click")
  }
}
