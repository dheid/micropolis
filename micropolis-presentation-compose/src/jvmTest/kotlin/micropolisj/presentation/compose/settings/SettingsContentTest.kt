package micropolisj.presentation.compose.settings

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.BatterySaver
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.setting.WheelMode
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class SettingsContentTest {
  private val saved = mutableListOf<GameOptions>()
  private var cancelled = 0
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

  private fun ComposeUiTest.show(options: GameOptions = GameOptions.defaults()) = setContent {
    SettingsContent(options, onSave = { saved.add(it) }, onCancel = { cancelled++ })
  }

  private fun ComposeUiTest.section(name: String) {
    onNode(hasText(name) and isSelectable()).performClick()
  }

  private fun ComposeUiTest.save(): GameOptions {
    onNodeWithText("Save").performClick()
    return saved.single()
  }

  @Test
  fun showsAnOptionThatIsOn() = runComposeUiTest {
    show(GameOptions.defaults().withSound(true))
    section("Sound and Input")

    onNodeWithText("Sound").assertIsOn()
  }

  @Test
  fun showsAnOptionThatIsOff() = runComposeUiTest {
    show(GameOptions.defaults().withUndo(false))

    onNodeWithText("Allow Undo").assertIsOff()
  }

  @Test
  fun showsTheDifficultyOfTheOptions() = runComposeUiTest {
    show(GameOptions.defaults().withDifficulty(1))

    onNodeWithText("Medium").assertIsSelected()
  }

  @Test
  fun switchesSoundOff() = runComposeUiTest {
    show()
    section("Sound and Input")

    onNodeWithText("Sound").performClick()

    assertThat(save().sound()).isFalse()
  }

  @Test
  fun showsTheUpdateCheckOffUntilTheOptIn() = runComposeUiTest {
    show()
    section("Sound and Input")

    onNodeWithText("Check for Updates at Start").assertIsOff()
  }

  @Test
  fun switchesTheUpdateCheckOn() = runComposeUiTest {
    show()
    section("Sound and Input")

    onNodeWithText("Check for Updates at Start").performClick()

    assertThat(save().updateCheck()).isTrue()
  }

  @Test
  fun switchesUndoOn() = runComposeUiTest {
    show()

    onNodeWithText("Allow Undo").performClick()

    assertThat(save().undo()).isTrue()
  }

  @Test
  fun switchesPraiseOff() = runComposeUiTest {
    show()
    section("Comfort and Access")

    onNodeWithText("Praise for Solved Problems").performClick()

    assertThat(save().praise()).isFalse()
  }

  @Test
  fun switchesExplanationsOff() = runComposeUiTest {
    show()
    section("Comfort and Access")

    onNodeWithText("Explain Problems").performClick()

    assertThat(save().explanations()).isFalse()
  }

  @Test
  fun switchesAutosaveOff() = runComposeUiTest {
    show()

    onNodeWithText("Save Automatically Every 5 Minutes").performClick()

    assertThat(save().autosave()).isFalse()
  }

  @Test
  fun switchesTimeTravelOff() = runComposeUiTest {
    show()
    section("Comfort and Access")

    onNodeWithText("Remember Earlier Moments for Time Travel").performClick()

    assertThat(save().checkpoint()).isFalse()
  }

  @Test
  fun switchesPauseInBackgroundOff() = runComposeUiTest {
    show()

    onNodeWithText("Pause in the Background and When Minimized").performClick()

    assertThat(save().pauseInBackground()).isFalse()
  }

  @Test
  fun switchesReducedMotionOn() = runComposeUiTest {
    show()
    section("Comfort and Access")

    onNodeWithText("Turn Off Shaking and Blinking").performClick()

    assertThat(save().reducedMotion()).isTrue()
  }

  @Test
  fun switchesResumeLastCityOn() = runComposeUiTest {
    show()

    onNodeWithText("Open the Last City at Start").performClick()

    assertThat(save().resumeLastCity()).isTrue()
  }

  @Test
  fun switchesSmoothScalingOff() = runComposeUiTest {
    show()
    section("Display")

    onNodeWithText("Smooth Scaling").performClick()

    assertThat(save().interpolation())
      .isEqualTo(micropolisj.foundation.setting.InterpolationMode.NEAREST_NEIGHBOR)
  }

  @Test
  fun choosesTheDifficulty() = runComposeUiTest {
    show()

    onNodeWithText("Hard").performClick()

    assertThat(save().difficulty()).isEqualTo(2)
  }

  @Test
  fun choosesTheModeOfNewCities() = runComposeUiTest {
    show()
    section("Display")

    onNodeWithText("Modern").performClick()

    assertThat(save().newCityMode()).isEqualTo(GameMode.MODERN)
  }

  @Test
  fun choosesTheTheme() = runComposeUiTest {
    show()

    section("Display")
    onNode(hasContentDescription("Color Theme")).performClick()
    onNode(hasText("Dark") and hasClickAction()).performClick()

    assertThat(save().theme()).isEqualTo(InterfaceTheme.DARK)
  }

  @Test
  fun choosesTheWheelMode() = runComposeUiTest {
    show()
    section("Sound and Input")

    onNode(hasContentDescription("Scroll Wheel and Two Fingers", substring = true)).performClick()
    onNode(hasText("Zoom") and hasClickAction()).performClick()

    assertThat(save().wheel()).isEqualTo(WheelMode.ZOOM)
  }

  @Test
  fun savesBatteryOnBatteryByDefault() = runComposeUiTest {
    show()
    section("Comfort and Access")

    onNode(hasContentDescription("Battery Saver", substring = true) and hasText("On Battery"))
      .assertExists()
  }

  @Test
  fun choosesTheBatterySaver() = runComposeUiTest {
    show()
    section("Comfort and Access")

    onNode(hasContentDescription("Battery Saver", substring = true)).performClick()
    onNode(hasText("Always") and hasClickAction()).performClick()

    assertThat(save().batterySaver()).isEqualTo(BatterySaver.ALWAYS)
  }

  @Test
  fun choosesTheLanguage() = runComposeUiTest {
    show()
    section("Display")

    onNode(hasContentDescription("Language")).performClick()
    onNodeWithText("Deutsch").performClick()

    assertThat(save().language()).isEqualTo("de")
  }

  @Test
  fun resetShowsTheDefaults() = runComposeUiTest {
    show(GameOptions.defaults().withSound(false))

    section("Sound and Input")
    onNodeWithText("Reset to Defaults").performClick()

    onNodeWithText("Sound").assertIsOn()
  }

  @Test
  fun resetThenSaveHandsOverTheDefaults() = runComposeUiTest {
    show(GameOptions.defaults().withSound(false).withDifficulty(2))

    onNodeWithText("Reset to Defaults").performClick()

    assertThat(save()).isEqualTo(GameOptions.defaults())
  }

  @Test
  fun saveWithoutChangeHandsOverTheOptionsAsTheyWere() = runComposeUiTest {
    val options = GameOptions.defaults().withUndo(true).withDifficulty(1)
    show(options)

    assertThat(save()).isEqualTo(options)
  }

  @Test
  fun saveClosesTheDialog() = runComposeUiTest {
    show()

    onNodeWithText("Save").performClick()

    assertThat(cancelled).isEqualTo(1)
  }

  @Test
  fun cancelHandsOverNothing() = runComposeUiTest {
    show()

    onNodeWithText("Allow Undo").performClick()
    onNodeWithText("Cancel").performClick()

    assertThat(saved).isEmpty()
  }

  @Test
  fun cancelClosesTheDialog() = runComposeUiTest {
    show()

    onNodeWithText("Cancel").performClick()

    assertThat(cancelled).isEqualTo(1)
  }

  @Test
  fun escapeClosesTheDialog() = runComposeUiTest {
    show()

    onNodeWithText("Allow Undo").performKeyInput { pressKey(Key.Escape) }

    assertThat(cancelled).isEqualTo(1)
  }

  @Test
  fun enterOnTheSaveButtonSaves() = runComposeUiTest {
    show()

    onNodeWithText("Save").performKeyInput { pressKey(Key.Enter) }

    assertThat(saved).hasSize(1)
  }

  @Test
  fun focusesTheSaveButton() = runComposeUiTest {
    show()

    onNodeWithText("Save").assertIsFocused()
  }
}
