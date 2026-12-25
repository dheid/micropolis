package micropolisj.presentation.compose.publish

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import java.nio.file.Path
import java.util.Locale
import micropolisj.presentation.client.score.publishing.ServerAnswer
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

private const val SEND = "Publish"

/** The dialog that publishes a result. */
@OptIn(ExperimentalTestApi::class)
class PublishDialogTest {

  @TempDir lateinit var folder: Path

  private val server = HeldServer()

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  @Test
  fun closesAndSendsNothingOnEnterAsItOpens() = runComposeUiTest {
    var closed = 0
    val model = publishing(folder, server)
    setContent { PublishScreen(model, {}) { closed++ } }

    onNode(isFocused()).performKeyInput { pressKey(Key.Enter) }

    assertThat(closed to server.sent.size).isEqualTo(1 to 0)
  }

  @Test
  fun sendsOnceWhenPublishIsPressed() = runComposeUiTest {
    val model = publishing(folder, server)
    setContent { PublishScreen(model, {}) {} }

    onNodeWithText(SEND).performClick()
    onNodeWithText(SEND).performClick()

    assertThat(server.sent).hasSize(1)
  }

  @Test
  fun switchesPublishOffWhileSending() = runComposeUiTest {
    val model = publishing(folder, server)
    setContent { PublishScreen(model, {}) {} }

    onNodeWithText(SEND).performClick()

    onNodeWithText(SEND).assertIsNotEnabled()
  }

  @Test
  fun tellsAScreenReaderWhatHappens() = runComposeUiTest {
    val model = publishing(folder, server)
    setContent { PublishScreen(model, {}) {} }

    onNodeWithText(SEND).performClick()
    server.answer.complete(ServerAnswer.OFFLINE)
    waitForIdle()

    onNode(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
      .assertTextContains(model.view().status())
  }

  @Test
  fun choosesACountryWithTheKeyboardAlone() = runComposeUiTest {
    val model = publishing(folder, server)
    setContent { PublishScreen(model, {}) {} }
    onNodeWithContentDescription("Country: Not Stated").performScrollTo().performClick()

    onNode(hasSetTextAction()).performTextInput("germ")
    onNode(hasSetTextAction()).performKeyInput { pressKey(Key.DirectionDown) }
    waitForIdle()

    assertThat(model.view().countries()[model.view().country()].code()).isEqualTo("DE")
  }

  @Test
  fun choosesACountryWithAClick() = runComposeUiTest {
    val model = publishing(folder, server)
    setContent { PublishScreen(model, {}) {} }
    onNodeWithContentDescription("Country: Not Stated").performScrollTo().performClick()
    onNode(hasSetTextAction()).performTextInput("japan")

    onNodeWithText("Japan").performScrollTo().performClick()
    waitForIdle()

    assertThat(model.view().countries()[model.view().country()].code()).isEqualTo("JP")
  }

  @Test
  fun takesAnotherName() = runComposeUiTest {
    val model = publishing(folder, server)
    val before = model.view().shown().first { it.field() == "name" }.value()
    setContent { PublishScreen(model, {}) {} }

    onNodeWithText("Another Name").performScrollTo().performClick()
    waitForIdle()

    onNodeWithText(before).assertDoesNotExist()
  }

  @Test
  fun opensThePrivacyPageOfTheWebsite() = runComposeUiTest {
    val opened = mutableListOf<String>()
    val model = publishing(folder, server)
    setContent { PublishScreen(model, { opened.add(it) }) {} }

    onNodeWithText("Privacy Policy").performClick()

    assertThat(opened).containsExactly("https://micropolis.daniel-heid.de/privacy/")
  }

  @Test
  fun focusesWhatHappensOncePublishIsOff() = runComposeUiTest {
    val model = publishing(folder, server)
    setContent { PublishScreen(model, {}) {} }

    onNodeWithText(SEND).performClick()
    waitForIdle()

    onNode(isFocused()).assertTextContains(model.view().status())
  }

  @Test
  fun showsFromTheStartThatTheResultIsBeingSent() = runComposeUiTest {
    val model = publishing(folder, server)
    model.publish()

    setContent { PublishScreen(model, {}) {} }

    onNodeWithText(model.view().status()).assertIsDisplayed()
  }
}
