package micropolisj.presentation.compose.settings

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasParent
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.setting.MusicStyle
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The music in the classic mode and the music style of the modern mode in the settings. */
@OptIn(ExperimentalTestApi::class)
class SettingsClassicMusicTest {
  private val heard = mutableListOf<GameOptions>()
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

  private fun ComposeUiTest.show(options: GameOptions = GameOptions.defaults()) {
    setContent {
      SettingsContent(options, onSave = {}, onCancel = {}, onPreview = { heard.add(it) })
    }
    onNode(hasText("Sound and Input") and isSelectable()).performClick()
  }

  private fun ComposeUiTest.classicModeMusic() =
    onNode(hasText("Music in the Classic Mode") and isToggleable())

  private fun ComposeUiTest.style(name: String) =
    onNode(hasText(name) and hasParent(hasContentDescription("Music Style in the Modern Mode")))

  @Test
  fun showsThatTheClassicModeIsSilentAtFirst() = runComposeUiTest {
    show()

    classicModeMusic().assertIsOff()
  }

  @Test
  fun saysWhyAClassicCityIsSilent() = runComposeUiTest {
    show()

    onNode(hasText("While Off, a Classic City Has No Music") and isToggleable()).assertExists()
  }

  @Test
  fun letsTheMusicOfTheClassicModeBeHeardAtOnce() = runComposeUiTest {
    show()

    classicModeMusic().performClick()

    assertThat(heard.single().classicModeMusic()).isTrue()
  }

  @Test
  fun showsTheModernStyleAtFirst() = runComposeUiTest {
    show()

    style("Modern").assertIsSelected()
  }

  @Test
  fun letsTheOtherStyleBeHeardAtOnce() = runComposeUiTest {
    show()

    style("Classic").performClick()

    assertThat(heard.single().musicStyle()).isEqualTo(MusicStyle.CLASSIC)
  }

  @Test
  fun disablesTheMusicOfTheClassicModeWhileTheMusicIsOff() = runComposeUiTest {
    show(GameOptions.defaults().withMusic(false))

    classicModeMusic().assertIsNotEnabled()
  }

  @Test
  fun disablesTheStyleWhileTheMusicIsOff() = runComposeUiTest {
    show(GameOptions.defaults().withMusic(false))

    style("Classic").assertIsNotEnabled()
  }
}
