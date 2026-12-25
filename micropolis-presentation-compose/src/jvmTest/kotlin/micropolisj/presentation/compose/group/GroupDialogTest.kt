package micropolisj.presentation.compose.group

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.compose.highscore.AllPlayers
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private const val CODE = "0123-4567-89AB-CDEF-P"

/** The dialog that starts, joins and leaves a group of friends. */
@OptIn(ExperimentalTestApi::class)
class GroupDialogTest {
  private val players = AllPlayers()
  private val copied = mutableListOf<String>()
  private var closed = 0

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun ComposeUiTest.open() {
    setContent { GroupScreen(players.model.group, { copied.add(it) }) { closed++ } }
    waitForIdle()
  }

  private fun ComposeUiTest.join(typed: String) {
    onNodeWithText("Group Code").performTextInput(typed)
    onNodeWithText("Join Group").performClick()
    waitForIdle()
  }

  @Test
  fun startsAGroupAndShowsItsCodeWithTheCopyButtonFocused() = runComposeUiTest {
    open()

    onNodeWithText("Start a Group").performClick()

    onNodeWithText("Copy Code").assertIsFocused()
  }

  @Test
  fun copiesTheCodeOfTheGroup() = runComposeUiTest {
    open()
    join(CODE)

    onNodeWithText("Copy Code").performClick()

    assertThat(copied).containsExactly(CODE)
  }

  @Test
  fun saysThatTheCodeWasCopied() = runComposeUiTest {
    open()
    join(CODE)

    onNodeWithText("Copy Code").performClick()

    onNodeWithText("Copied. Paste it into a message to your friends.").assertIsDisplayed()
  }

  @Test
  fun joinsWithEnterInTheFieldInsteadOfClosing() = runComposeUiTest {
    open()
    onNodeWithText("Group Code").performTextInput("0123456789abcdefp")

    onNodeWithText("0123456789abcdefp").performKeyInput { pressKey(Key.Enter) }
    waitForIdle()

    assertThat(players.profile.group().map { it.written() } to closed)
      .isEqualTo(java.util.Optional.of(CODE) to 0)
  }

  @Test
  fun saysWhyACodeIsRefused() = runComposeUiTest {
    open()

    join("1023-4567-89AB-CDEF-P")

    onNodeWithText("This code has a typing mistake", substring = true).assertIsDisplayed()
  }

  @Test
  fun saysWhoSeesTheListAndWhatIsSent() = runComposeUiTest {
    open()

    onNodeWithText("Whoever has the code of the group sees its list.", substring = true)
      .assertIsDisplayed()
  }

  @Test
  fun asksBeforeLeavingWithStayingAsTheDefault() = runComposeUiTest {
    open()
    join(CODE)

    onNodeWithText("Leave Group…").performClick()

    onNodeWithText("Stay").assertIsFocused()
  }

  @Test
  fun leavesTheGroupOnceItIsConfirmed() = runComposeUiTest {
    open()
    join(CODE)
    onNodeWithText("Leave Group…").performClick()

    onNodeWithText("Leave Group").performClick()

    assertThat(players.profile.group()).isEmpty
  }

  @Test
  fun keepsTheGroupOnEscapeFromTheQuestion() = runComposeUiTest {
    open()
    join(CODE)
    onNodeWithText("Leave Group…").performClick()

    onNodeWithText("Stay").performKeyInput { pressKey(Key.Escape) }

    onNodeWithText("Leave Group…").assertIsDisplayed()
  }
}
