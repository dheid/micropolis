package micropolisj.presentation.compose.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The controls of a section of the settings line up in one column of the same width. */
@OptIn(ExperimentalTestApi::class)
class SettingsAlignmentTest {
  private fun ComposeUiTest.showDisplay() {
    setContent {
      MicropolisTheme(InterfaceTheme.LIGHT) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
        }
      }
    }
    onNodeWithText("Display").performClick()
  }

  private fun ComposeUiTest.edges(description: String) =
    onNodeWithContentDescription(description, substring = true)
      .fetchSemanticsNode()
      .boundsInRoot
      .let {
        it.left to it.right
      }

  @Test
  fun linesUpTheChoicesAndTheDropDowns() = runComposeUiTest {
    showDisplay()

    assertThat(listOf(edges("Color Theme"), edges("Language"), edges("Zoom")).distinct()).hasSize(1)
  }
}
