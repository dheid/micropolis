package micropolisj.presentation.compose.settings

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.dialog.DialogHost
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** What is heard of the music once the settings dialog is closed. */
@OptIn(ExperimentalTestApi::class)
class SettingsDialogMusicTest {
  private val host = DialogHost()
  private val heard = mutableListOf<Boolean>()
  private lateinit var previous: Locale

  @BeforeEach
  fun useEnglish() {
    previous = Locale.getDefault()
    Locale.setDefault(Locale.ENGLISH)
  }

  @AfterEach
  fun restoreLocale() {
    Locale.setDefault(previous)
  }

  private fun ComposeUiTest.switchTheMusicOff() {
    showSettingsDialog(host, GameOptions.defaults(), 1f, onPreview = { heard.add(it.music()) }) {}
    setContent { host.dialogs().singleOrNull()?.Content() }
    onNode(hasText("Sound and Input") and isSelectable()).performClick()
    onNodeWithText("Music").performClick()
  }

  @Test
  fun restoresTheMusicOnCancel() = runComposeUiTest {
    switchTheMusicOff()

    onNodeWithText("Cancel").performClick()

    assertThat(heard).containsExactly(false, true)
  }

  @Test
  fun restoresTheMusicWhenTheWindowIsClosed() = runComposeUiTest {
    switchTheMusicOff()

    runOnIdle { host.dialogs().single().closeRequested() }

    assertThat(heard).containsExactly(false, true)
  }

  @Test
  fun keepsTheMusicAsItWasSaved() = runComposeUiTest {
    switchTheMusicOff()

    onNodeWithText("Save").performClick()

    assertThat(heard).containsExactly(false)
  }
}
