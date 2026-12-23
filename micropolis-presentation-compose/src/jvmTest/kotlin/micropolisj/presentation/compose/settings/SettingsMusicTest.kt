package micropolisj.presentation.compose.settings

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The switch and the volume of the music in the settings. */
@OptIn(ExperimentalTestApi::class)
class SettingsMusicTest {
  private val saved = mutableListOf<GameOptions>()
  private val heard = mutableListOf<Pair<Boolean, Int>>()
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
      SettingsContent(
        options,
        onSave = { saved.add(it) },
        onCancel = {},
        onPreview = { heard.add(it.music() to it.musicVolume()) },
      )
    }
    onNode(hasText("Sound and Input") and isSelectable()).performClick()
  }

  private fun ComposeUiTest.slider() = onNode(hasContentDescription("Music Volume"))

  private fun ComposeUiTest.louder() {
    slider().requestFocus()
    slider().performKeyInput { pressKey(Key.DirectionRight) }
  }

  private fun ComposeUiTest.save(): GameOptions {
    onNodeWithText("Save").performClick()
    return saved.single()
  }

  @Test
  fun switchesTheMusicOff() = runComposeUiTest {
    show()

    onNodeWithText("Music").performClick()

    assertThat(save().music()).isFalse()
  }

  @Test
  fun raisesTheVolumeByOneWithAnArrowKey() = runComposeUiTest {
    show()

    louder()

    assertThat(save().musicVolume()).isEqualTo(61)
  }

  @Test
  fun tellsAScreenReaderTheVolume() = runComposeUiTest {
    show()

    slider().assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "60%"))
  }

  @Test
  fun disablesTheVolumeWhileTheMusicIsOff() = runComposeUiTest {
    show(GameOptions.defaults().withMusic(false))

    slider().assertIsNotEnabled()
  }

  @Test
  fun letsTheVolumeBeHeardAtOnce() = runComposeUiTest {
    show()

    louder()

    assertThat(heard).containsExactly(true to 61)
  }

  @Test
  fun letsTheSwitchBeHeardAtOnce() = runComposeUiTest {
    show()

    onNodeWithText("Music").performClick()

    assertThat(heard).containsExactly(false to 60)
  }
}
