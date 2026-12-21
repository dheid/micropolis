package micropolisj.presentation.compose.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.map.LocalGpuRendering
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * The filter field above the switches of the map effects narrows them down while the player types.
 */
@OptIn(ExperimentalTestApi::class)
class SettingsEffectsFilterTest {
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

  private fun ComposeUiTest.show(gpu: Boolean = true) {
    setContent {
      CompositionLocalProvider(LocalGpuRendering provides gpu) {
        SettingsContent(
          GameOptions.defaults(),
          onSave = {},
          onCancel = {},
          cityMode = GameMode.MODERN,
        )
      }
    }
    onNodeWithText("Modern Mode Effects").performClick()
  }

  private fun ComposeUiTest.type(text: String) {
    onNode(hasSetTextAction()).performTextInput(text)
  }

  @Test
  fun keepsTheEffectsThatContainTheText() = runComposeUiTest {
    show()
    type("smog")

    onNodeWithText("Smog Over Polluted Areas").assertExists()
  }

  @Test
  fun hidesTheEffectsWithoutTheText() = runComposeUiTest {
    show()
    type("smog")

    onNodeWithText("Night Look").assertDoesNotExist()
  }

  @Test
  fun ignoresTheCaseOfTheText() = runComposeUiTest {
    show()
    type("SMOG")

    onNodeWithText("Smog Over Polluted Areas").assertExists()
  }

  @Test
  fun alsoSearchesTheNoteBelowAnEffect() = runComposeUiTest {
    show(gpu = false)
    type("graphics card")

    onNodeWithText("Shimmering Water").assertExists()
  }

  @Test
  fun showsEverythingAgainWhenTheFieldIsCleared() = runComposeUiTest {
    show()
    type("smog")
    onNodeWithContentDescription("Clear Filter").performClick()

    onNodeWithText("Night Look").assertExists()
  }

  @Test
  fun saysWhenNoEffectMatches() = runComposeUiTest {
    show()
    type("zzz")

    onNodeWithText("No effect matches the filter.").assertExists()
  }

  @Test
  fun keepsTheQualityRowWhileFiltering() = runComposeUiTest {
    show()
    type("zzz")

    onNodeWithText("Effect Quality").assertExists()
  }

  @Test
  fun offersNoClearButtonWhileTheFieldIsEmpty() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Clear Filter").assertDoesNotExist()
  }
}
