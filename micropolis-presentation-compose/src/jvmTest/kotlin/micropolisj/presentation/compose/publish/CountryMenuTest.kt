package micropolisj.presentation.compose.publish

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import java.nio.file.Path
import java.util.Locale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** The menu with the countries opens over the dialog and gives the room back. */
@OptIn(ExperimentalTestApi::class)
class CountryMenuTest {
  @TempDir lateinit var folder: Path

  private var closed = 0

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  /** Opens the menu, searches for Japan and marks it with an arrow key. */
  private fun ComposeUiTest.markJapan() {
    val model = publishing(folder, HeldServer())
    setContent { PublishScreen(model, {}) { closed++ } }
    onNodeWithContentDescription("Country: Not Stated").performClick()
    onNode(hasSetTextAction()).performTextInput("japan")
    onNode(hasSetTextAction()).performKeyInput { pressKey(Key.DirectionDown) }
    waitForIdle()
  }

  @Test
  fun closesOnEnter() = runComposeUiTest {
    markJapan()

    onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Enter) }
    waitForIdle()

    onNode(hasSetTextAction()).assertDoesNotExist()
  }

  @Test
  fun leavesTheDialogOpenOnEnter() = runComposeUiTest {
    markJapan()

    onNode(hasSetTextAction()).performKeyInput { pressKey(Key.Enter) }
    waitForIdle()

    assertThat(closed).isZero()
  }

  @Test
  fun namesTheChosenCountryOnItsButton() = runComposeUiTest {
    markJapan()

    onNodeWithContentDescription("Country: Japan").assertIsDisplayed()
  }

  @Test
  fun saysThatNoCountryMatches() = runComposeUiTest {
    markJapan()

    onNode(hasSetTextAction()).performTextInput("xyz")

    onNodeWithText("No country matches.").assertIsDisplayed()
  }
}
