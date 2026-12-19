package micropolisj.presentation.compose.report

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithContentDescription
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
  private val opened = mutableListOf<ReportInput>()
  private var cancelled = false

  private fun ComposeUiTest.show(picture: ImageBitmap? = ImageBitmap(4, 3)) = setContent {
    ReportContent(
      TEXTS,
      picture,
      preview = { "sent: ${it.happened}" },
      acceptsReply = { it != "nobody" },
      onSend = { sent.add(it) },
      onForm = { opened.add(it) },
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

    onNodeWithText("Send").performClick()

    assertThat(sent).containsExactly(ReportInput("no power", withPicture = true, withCity = false))
  }

  @Test
  fun leavesOutThePictureThePlayerUnchecks() = runComposeUiTest {
    show()
    onNodeWithText("Picture").performClick()

    onNodeWithText("Send").performClick()

    assertThat(sent.single().withPicture).isFalse()
  }

  @Test
  fun offersNoPictureWithoutOne() = runComposeUiTest {
    show(picture = null)

    onNodeWithText("Send").performClick()

    assertThat(sent.single().withPicture).isFalse()
  }

  @Test
  fun foldsAwayWhatIsSent() = runComposeUiTest {
    show()

    onNodeWithText("sent: ").assertDoesNotExist()
  }

  @Test
  fun asksForWhatWasExpectedInTheEmptyField() = runComposeUiTest {
    show()

    onNodeWithText("Hint", substring = true, useUnmergedTree = true).assertExists()
  }

  @Test
  fun showsWhatIsSentAsThePlayerTypes() = runComposeUiTest {
    show()
    onNodeWithContentDescription("Details, folded").performClick()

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

    onNodeWithText("Reply").assertIsFocused()
  }

  @Test
  fun handsTheInputToTheForm() = runComposeUiTest {
    show(picture = null)
    onNodeWithText("Happened").performTextInput("no power")

    onNodeWithText("Form").performClick()

    assertThat(opened).containsExactly(ReportInput("no power", withCity = true))
  }

  @Test
  fun sendsNothingWithAnInvalidReplyAddress() = runComposeUiTest {
    show()
    onNodeWithText("Reply").performTextInput("nobody")

    onNodeWithText("Send").performClick()

    assertThat(sent).isEmpty()
  }

  @Test
  fun tellsThatTheReplyAddressIsInvalid() = runComposeUiTest {
    show()
    onNodeWithText("Reply").performTextInput("nobody")

    onNodeWithText("Send").performClick()

    onNodeWithText("Invalid").assertExists()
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
        happened = "Happened",
        hint = "Hint",
        reply = "Reply",
        replyInvalid = "Invalid",
        picture = "Picture",
        pictureDescription = "Picture of the window",
        city = "City",
        details = "Details",
        unfolded = "unfolded",
        folded = "folded",
        notice = "Notice",
        cancel = "Cancel",
        form = "Form",
        send = "Send",
      )
  }
}
