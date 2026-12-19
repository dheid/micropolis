package micropolisj.presentation.compose.report

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ReportContentTest {
  private val sent = mutableListOf<ReportInput>()
  private var cancelled = false

  private fun ComposeUiTest.show(picture: ImageBitmap? = ImageBitmap(4, 3)) = setContent {
    ReportContent(
      TEXTS,
      picture,
      preview = { happened, _, _ -> "sent: $happened" },
      onSend = { sent.add(it) },
      onCancel = { cancelled = true },
    )
  }

  @Test
  fun focusesTheFirstField() = runComposeUiTest {
    show()

    onNodeWithText("Happened").assertIsFocused()
  }

  @Test
  fun sendsWhatThePlayerWroteAndChose() = runComposeUiTest {
    show()
    onNodeWithText("Happened").performTextInput("no power")
    onNodeWithText("City").performClick()

    onNodeWithText("Open").performClick()

    assertThat(sent)
      .containsExactly(ReportInput("no power", "", "", withPicture = true, withCity = true))
  }

  @Test
  fun leavesOutThePictureThePlayerUnchecks() = runComposeUiTest {
    show()
    onNodeWithText("Picture").performClick()

    onNodeWithText("Open").performClick()

    assertThat(sent.single().withPicture).isFalse()
  }

  @Test
  fun offersNoPictureWithoutOne() = runComposeUiTest {
    show(picture = null)

    onNodeWithText("Open").performClick()

    assertThat(sent.single().withPicture).isFalse()
  }

  @Test
  fun showsWhatIsSentAsThePlayerTypes() = runComposeUiTest {
    show()

    onNodeWithText("Happened").performTextInput("no water")

    onNodeWithText("sent: no water").assertExists()
  }

  @Test
  fun keepsTheDialogOpenWhenEnterStartsANewLine() = runComposeUiTest {
    show()

    onNodeWithText("Happened").performKeyInput { pressKey(Key.Enter) }

    assertThat(sent).isEmpty()
  }

  @Test
  fun tabLeavesAField() = runComposeUiTest {
    show()

    onNodeWithText("Happened").performKeyInput { pressKey(Key.Tab) }

    onNodeWithText("Expected").assertIsFocused()
  }

  @Test
  fun escapeCancels() = runComposeUiTest {
    show()

    onNodeWithText("Happened").performKeyInput { pressKey(Key.Escape) }

    assertThat(cancelled).isTrue()
  }

  private companion object {
    val TEXTS =
      ReportTexts(
        notice = "Public",
        security = "Security",
        happened = "Happened",
        expected = "Expected",
        steps = "Steps",
        picture = "Picture",
        pictureDescription = "Picture of the window",
        city = "City",
        preview = "Sent",
        cancel = "Cancel",
        open = "Open",
      )
  }
}
