package micropolisj.presentation.compose.highscore

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import java.nio.file.Path
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.prompt.HighscoreSpecs
import micropolisj.presentation.client.prompt.PromptSpecs
import micropolisj.presentation.client.score.publishing.ServerAnswer
import micropolisj.presentation.client.text.GuiStrings
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.group.GroupScreen
import micropolisj.presentation.compose.newcity.showChallengeCode
import micropolisj.presentation.compose.prompt.askPrompt
import micropolisj.presentation.compose.publish.HeldServer
import micropolisj.presentation.compose.publish.PublishScreen
import micropolisj.presentation.compose.publish.publishing
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** The dialogs around the highscores show only what the moment needs, so they stay low. */
@OptIn(ExperimentalTestApi::class)
class HighscoreDialogSizesTest {
  @TempDir lateinit var folder: Path

  private val server = HeldServer()

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun heightOfPublish(name: String, act: ComposeUiTest.() -> Unit = {}): Int {
    val model = publishing(folder, server)
    return sizeOfDialog(name, { PublishScreen(model, {}) {} }, act).height
  }

  private fun heightOfGroup(name: String, act: ComposeUiTest.() -> Unit = {}): Int {
    val players = AllPlayers()
    return sizeOfDialog(name, { GroupScreen(players.model.group, {}) {} }, act).height
  }

  private fun heightOfHosted(name: String, open: (DialogHost) -> Unit): Int {
    val host = DialogHost()
    open(host)
    return sizeOfDialog(name, { host.dialogs().last().Content() }).height
  }

  @Test
  fun publishingFitsOnHalfAScreen() {
    assertThat(heightOfPublish("publish")).isLessThan(520)
  }

  @Test
  fun publishingWithEverythingUnfoldedFitsOnASmallScreen() {
    val height =
      heightOfPublish("publish-open") {
        onNodeWithText("Day, Platform, Version and City Facts").performClick()
      }

    assertThat(height).isLessThan(740)
  }

  @Test
  fun aSentResultLeavesOnlyWhatCameOfIt() {
    val height =
      heightOfPublish("publish-sent") {
        onNodeWithText("Publish").performClick()
        server.answer.complete(ServerAnswer.TAKEN)
      }

    assertThat(height).isLessThan(160)
  }

  @Test
  fun joiningAGroupTakesFewLines() {
    assertThat(heightOfGroup("group")).isLessThan(320)
  }

  @Test
  fun theOwnGroupTakesFewerLines() {
    val height = heightOfGroup("group-own") { onNodeWithText("Start a Group").performClick() }

    assertThat(height).isLessThan(220)
  }

  @Test
  fun aChallengeCodeTakesOneField() {
    val height = heightOfHosted("code") { showChallengeCode(it, InterfaceTheme.LIGHT, 1f) }

    assertThat(height).isLessThan(170)
  }

  @Test
  fun aQuestionAboutAResultIsLow() {
    val specs = HighscoreSpecs(PromptSpecs(GuiStrings.STRINGS), GuiStrings.STRINGS)

    val height =
      heightOfHosted("question") {
        askPrompt(it, specs.unpublishing("Springfield"), "", InterfaceTheme.LIGHT, 1f)
      }

    assertThat(height).isLessThan(170)
  }
}
