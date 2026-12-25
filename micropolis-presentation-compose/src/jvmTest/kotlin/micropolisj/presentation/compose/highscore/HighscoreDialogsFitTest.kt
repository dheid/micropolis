package micropolisj.presentation.compose.highscore

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import java.nio.file.Path
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.dialog.DialogHost
import micropolisj.presentation.compose.dialog.LARGEST_INTERFACE_SIZE
import micropolisj.presentation.compose.dialog.showOnASmallScreen
import micropolisj.presentation.compose.dialog.showsThePrimaryButton
import micropolisj.presentation.compose.group.askGroup
import micropolisj.presentation.compose.publish.HeldServer
import micropolisj.presentation.compose.publish.askPublish
import micropolisj.presentation.compose.publish.publishing
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

/** The dialogs around the highscores at the largest interface size on a small screen. */
@OptIn(ExperimentalTestApi::class)
class HighscoreDialogsFitTest {
  @TempDir lateinit var folder: Path

  private val host = DialogHost()

  private fun keepsItsButtonInView() = runComposeUiTest {
    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }

  @Test
  fun publishingFits() {
    val model = publishing(folder, HeldServer())
    askPublish(host, InterfaceTheme.LIGHT, LARGEST_INTERFACE_SIZE, model) {}

    keepsItsButtonInView()
  }

  @Test
  fun theGroupFits() {
    askGroup(host, InterfaceTheme.LIGHT, LARGEST_INTERFACE_SIZE, AllPlayers().model.group)

    keepsItsButtonInView()
  }
}
