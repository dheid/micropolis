package micropolisj.presentation.compose.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.EffectPresets
import micropolisj.presentation.client.setting.EffectQuality
import micropolisj.presentation.client.setting.EffectSwitch
import micropolisj.presentation.client.setting.EffectTexts
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.compose.map.LocalGpuRendering
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The choice of the quality of the map effects above the single switches of the settings. */
@OptIn(ExperimentalTestApi::class)
class SettingsEffectQualityTest {
  private lateinit var previous: Locale
  private var saved: GameOptions? = null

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
      CompositionLocalProvider(LocalGpuRendering provides true) {
        SettingsContent(
          options,
          onSave = { saved = it },
          onCancel = {},
          cityMode = GameMode.MODERN,
        )
      }
    }
    onNodeWithText("Modern Mode Effects").performClick()
  }

  private fun ComposeUiTest.save() = onNodeWithText("Save").performClick()

  @Test
  fun showsTheQualityOfTheOptions() = runComposeUiTest {
    show(GameOptions.defaults().withQuality(EffectQuality.LOW))

    onNodeWithText("Low").assertIsSelected()
  }

  @Test
  fun namesTheChoiceForAScreenReader() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Effect Quality").assertExists()
  }

  @Test
  fun handsOverTheEffectsOfAChosenPreset() = runComposeUiTest {
    show()
    onNodeWithText("Low").performClick()
    save()

    assertThat(saved?.effectsOn())
      .containsExactlyInAnyOrderElementsOf(
        EffectPresets.effects(EffectQuality.LOW) + MapEffect.DAY_LIGHT
      )
  }

  @Test
  fun handsOverTheChosenQuality() = runComposeUiTest {
    show()
    onNodeWithText("Off").performClick()
    save()

    assertThat(saved?.effectQuality()).isEqualTo(EffectQuality.OFF)
  }

  @Test
  fun choosesAQualityWithTheKeyboardAlone() = runComposeUiTest {
    show(GameOptions.defaults().withQuality(EffectQuality.LOW))

    onNodeWithText("Low").requestFocus().performKeyInput { pressKey(Key.DirectionRight) }

    onNodeWithText("High").assertIsSelected()
  }

  @Test
  fun showsACustomChoiceAfterASingleSwitch() = runComposeUiTest {
    show()
    onNodeWithText(effectName(MapEffect.SMOG)).performScrollTo().performClick()

    onNodeWithText("Custom").assertIsSelected()
  }

  @Test
  fun keepsTheQualityWhenTheNightLookIsSwitchedOn() = runComposeUiTest {
    show()
    onNodeWithText("Night Look").performScrollTo().performClick()

    onNodeWithText("High").assertIsSelected()
  }

  private fun effectName(effect: EffectSwitch): String =
    java.util.ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH)
      .getString(EffectTexts.textKeyOf(effect))
}
