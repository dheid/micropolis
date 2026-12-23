package micropolisj.presentation.compose.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.EffectSwitch
import micropolisj.presentation.client.setting.EffectTexts
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.setting.MapEffect
import micropolisj.presentation.compose.map.LocalGpuRendering
import micropolisj.presentation.compose.showsFocusRing
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The section of the settings with one switch per effect of the modern mode. */
@OptIn(ExperimentalTestApi::class)
class SettingsEffectsTest {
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

  private fun ComposeUiTest.show(
    options: GameOptions = GameOptions.defaults().withEffects(emptySet()),
    cityMode: GameMode = GameMode.CLASSIC,
    gpu: Boolean = true,
  ) {
    setContent {
      CompositionLocalProvider(LocalGpuRendering provides gpu) {
        SettingsContent(options, onSave = { saved = it }, onCancel = {}, cityMode = cityMode)
      }
    }
    onNodeWithText("Modern Mode Effects").performClick()
  }

  private fun classicOptions(): GameOptions =
    GameOptions.defaults().withEffects(emptySet()).withNewCityMode(GameMode.CLASSIC)

  private fun ComposeUiTest.textCount(text: String, substring: Boolean = false): Int =
    onAllNodesWithText(text, substring).fetchSemanticsNodes().size

  @Test
  fun listsTheSectionOfTheEffects() = runComposeUiTest {
    show()

    assertThat(textCount("Modern Mode Effects")).isGreaterThan(0)
  }

  @Test
  fun showsASwitchForEveryEffect() = runComposeUiTest {
    show()

    assertThat(EffectSwitch.all().filter { textCount(effectName(it)) == 0 }).isEmpty()
  }

  @Test
  fun disablesTheSwitchesInTheClassicMode() = runComposeUiTest {
    show(classicOptions())

    onNodeWithText("Night Look").assertIsNotEnabled()
  }

  @Test
  fun explainsWhyTheSwitchesAreDisabled() = runComposeUiTest {
    show(classicOptions())

    assertThat(textCount("of these effects need the modern mode", substring = true)).isEqualTo(1)
  }

  @Test
  fun enablesTheSwitchesInAModernCity() = runComposeUiTest {
    show(cityMode = GameMode.MODERN)

    onNodeWithText("Night Look").assertIsEnabled()
  }

  @Test
  fun enablesTheSwitchesWhenNewCitiesAreModern() = runComposeUiTest {
    show(GameOptions.defaults().withNewCityMode(GameMode.MODERN))

    onNodeWithText("Night Look").assertIsEnabled()
  }

  @Test
  fun hidesTheExplanationInTheModernMode() = runComposeUiTest {
    show(cityMode = GameMode.MODERN)

    assertThat(textCount("of these effects need the modern mode", substring = true)).isZero()
  }

  @Test
  fun handsOverAnEffectThatWasSwitchedOn() = runComposeUiTest {
    show(cityMode = GameMode.MODERN)
    onNodeWithText("Night Look").performClick()
    onNodeWithText("Save").performClick()

    assertThat(saved?.effectsOn()).containsExactly(MapEffect.NIGHT_LOOK)
  }

  @Test
  fun saysThatAShaderNeedsAGpuWithoutOne() = runComposeUiTest {
    show(cityMode = GameMode.MODERN, gpu = false)

    assertThat(textCount("Needs a Graphics Card", substring = true)).isGreaterThan(0)
  }

  @Test
  fun saysNothingOfTheGpuWithOne() = runComposeUiTest {
    show(cityMode = GameMode.MODERN, gpu = true)

    assertThat(textCount("Graphics Card", substring = true)).isZero()
  }

  @Test
  fun saysThatAnEffectIsDrawnMoreSimplyWithoutAGpu() = runComposeUiTest {
    show(cityMode = GameMode.MODERN, gpu = false)

    assertThat(textCount("Drawn More Simply Here", substring = true)).isGreaterThan(0)
  }

  @Test
  fun ringsAnEffectSwitchThatHasTheFocus() = runComposeUiTest {
    show(cityMode = GameMode.MODERN)

    assertThat(onNodeWithText("Night Look").showsFocusRing()).isTrue()
  }

  @Test
  fun letsTheLastSwitchBeScrolledToAndSwitchedOn() = runComposeUiTest {
    show(cityMode = GameMode.MODERN)
    onNodeWithText(effectName(EffectSwitch.all().last())).performScrollTo().performClick()
    onNodeWithText("Save").performClick()

    assertThat(saved?.effectsOn()).containsExactly(EffectSwitch.all().last())
  }

  @Test
  fun showsAScrollbarWhileTheRowsDoNotFit() = runComposeUiTest {
    show(cityMode = GameMode.MODERN)

    onNodeWithTag("effects-scrollbar").assertExists()
  }

  private fun effectName(effect: EffectSwitch): String =
    java.util.ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH)
      .getString(EffectTexts.textKeyOf(effect))
}
