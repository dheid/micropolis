package micropolisj.presentation.compose.sound

import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.compose.dialog.DialogAction
import micropolisj.presentation.compose.dialog.DialogButtons
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.dialog.FoldedPart
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class DialogSoundTest {
  private val audio = RecordedAudio()

  private fun ComposeUiTest.showButtons() = setContent {
    audio.Hearing {
      DialogButtons(
        DialogAction("Save") { audio.heard.add("saved") },
        cancel = DialogAction("Cancel") { audio.heard.add("cancelled") },
      ) {
        Text("Body")
      }
    }
  }

  @Test
  fun `the primary button clicks after it acted`() = runComposeUiTest {
    showButtons()

    onNodeWithText("Save").performClick()

    assertThat(audio.heard).containsExactly("saved", "click")
  }

  @Test
  fun `another button of the footer clicks`() = runComposeUiTest {
    showButtons()

    onNodeWithText("Cancel").performClick()

    assertThat(audio.heard).containsExactly("cancelled", "click")
  }

  @Test
  fun `Enter sounds as the click of the primary button`() = runComposeUiTest {
    showButtons()

    onNodeWithText("Body").performKeyInput { pressKey(Key.Enter) }

    assertThat(audio.heard).containsExactly("saved", "click")
  }

  @Test
  fun `Escape sounds as the click of the button that cancels`() = runComposeUiTest {
    showButtons()

    onNodeWithText("Save").performKeyInput { pressKey(Key.Escape) }

    assertThat(audio.heard).containsExactly("cancelled", "click")
  }

  @Test
  fun `a part that unfolds clicks`() = runComposeUiTest {
    setContent { audio.Hearing { FoldedPart("More", "open", "closed") { Text("Details") } } }

    onNodeWithText("More").performClick()

    assertThat(audio.heard).containsExactly("click")
  }

  private val host = DialogHost().also { it.audio = audio }

  @Test
  fun `a dialog is heard as it opens`() {
    host.ask("title", closed = 0) { _ -> }

    assertThat(audio.heard).containsExactly("opened")
  }

  @Test
  fun `a dialog is heard as it closes, but only once`() {
    val dialog = host.open("title", closing = {}) { _: (Int) -> Unit -> }

    dialog.answer(1)
    dialog.answer(2)

    assertThat(audio.heard).containsExactly("opened", "closed")
  }

  @Test
  fun `the content of a dialog is heard as the dialogs are`() = runComposeUiTest {
    val dialog =
      host.open("title", closing = {}) { _: (Int) -> Unit ->
        FoldedPart("More", "open", "closed") { Text("Details") }
      }
    setContent { dialog.Content() }

    onNodeWithText("More").performClick()

    assertThat(audio.heard).containsExactly("opened", "click")
  }
}
