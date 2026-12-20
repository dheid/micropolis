package micropolisj.presentation.compose.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/** A setting whose name does not say what it does has a hint, read together with its name. */
@OptIn(ExperimentalTestApi::class)
class SettingsHintTest {
  private fun ComposeUiTest.showDisplay() {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
      }
    }
    onNodeWithText("Display").performClick()
  }

  @Test
  fun readsTheHintWithASwitch() = runComposeUiTest {
    showDisplay()

    onNode(hasText("Smooth Scaling") and isToggleable())
      .assert(hasText("Soft Instead of Blocky Map Graphics"))
  }

  @Test
  fun readsTheHintWithADropDown() = runComposeUiTest {
    showDisplay()

    onNodeWithContentDescription("Zoom. Size of the Tiles on the Map").assertExists()
  }
}
