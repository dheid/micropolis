package micropolisj.presentation.compose.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.map.LocalGpuRendering
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The switches of the shadows that only the classic pictures get. */
@OptIn(ExperimentalTestApi::class)
class SettingsClassicEffectsTest {
  private fun ComposeUiTest.show(cityMode: GameMode, newCityMode: GameMode) {
    setContent {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ENGLISH,
        LocalGpuRendering provides true,
      ) {
        SettingsContent(
          GameOptions.defaults().withNewCityMode(newCityMode),
          onSave = {},
          onCancel = {},
          cityMode = cityMode,
        )
      }
    }
    onNode(hasText("Modern Mode Effects") and isSelectable()).performClick()
  }

  @Test
  fun enablesTheirSwitchesInAClassicCity() = runComposeUiTest {
    show(GameMode.CLASSIC, GameMode.CLASSIC)

    onNodeWithText("Contact Shadows").assertIsEnabled()
  }

  @Test
  fun disablesTheirSwitchesWhereEverythingIsModern() = runComposeUiTest {
    show(GameMode.MODERN, GameMode.MODERN)

    onNodeWithText("Contact Shadows").assertIsNotEnabled()
  }

  @Test
  fun saysWhyTheirSwitchesAreDisabled() = runComposeUiTest {
    show(GameMode.MODERN, GameMode.MODERN)

    assertThat(onAllNodes(hasText("Shown in the Classic Mode Only")).fetchSemanticsNodes())
      .hasSize(2)
  }
}
