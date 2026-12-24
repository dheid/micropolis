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

/** The switch and the volume of the ambient sounds in the settings. */
@OptIn(ExperimentalTestApi::class)
class SettingsAmbienceTest {
  private val saved = mutableListOf<GameOptions>()
  private val previewed = mutableListOf<GameOptions>()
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
        onPreview = { previewed.add(it) },
      )
    }
    onNode(hasText("Audio") and isSelectable()).performClick()
  }

  private fun ComposeUiTest.slider() = onNode(hasContentDescription("Ambient Volume"))

  private fun ComposeUiTest.louder() {
    slider().requestFocus()
    slider().performKeyInput { pressKey(Key.DirectionRight) }
  }

  @Test
  fun switchesTheAmbienceOff() = runComposeUiTest {
    show()

    onNodeWithText("Ambient Sounds").performClick()
    onNodeWithText("Save").performClick()

    assertThat(saved.single().ambience()).isFalse()
  }

  @Test
  fun raisesTheVolumeByOneWithAnArrowKey() = runComposeUiTest {
    show()

    louder()
    onNodeWithText("Save").performClick()

    assertThat(saved.single().ambienceVolume()).isEqualTo(81)
  }

  @Test
  fun letsTheNewVolumeBeHeardAtOnce() = runComposeUiTest {
    show()

    louder()

    assertThat(previewed.last().ambienceVolume()).isEqualTo(81)
  }

  @Test
  fun tellsAScreenReaderTheVolume() = runComposeUiTest {
    show(GameOptions.defaults().withAmbienceVolume(35))

    slider().assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "35%"))
  }

  @Test
  fun disablesTheVolumeWhileTheAmbienceIsOff() = runComposeUiTest {
    show(GameOptions.defaults().withAmbience(false))

    slider().assertIsNotEnabled()
  }
}
