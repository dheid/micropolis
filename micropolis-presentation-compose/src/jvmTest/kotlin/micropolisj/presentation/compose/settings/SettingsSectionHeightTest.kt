package micropolisj.presentation.compose.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.Themed
import micropolisj.presentation.compose.dialog.DialogFrame
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val SECTIONS =
  listOf("Display", "Comfort and Access", "Sound and Input", "Modern Mode Effects", "Game")

/** The settings dialog keeps its size, whatever section the player looks at. */
@OptIn(ExperimentalTestApi::class)
class SettingsSectionHeightTest {
  private val sizes = mutableListOf<IntSize>()

  private fun ComposeUiTest.visitAllSections(screen: DpSize) {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        Themed(InterfaceTheme.LIGHT, 1f) {
          DialogFrame(screen, onPreferredSize = { sizes.add(it) }) {
            SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
          }
        }
      }
    }
    waitForIdle()
    // only what changes after the dialog has opened
    sizes.clear()
    SECTIONS.forEach { name ->
      onNode(hasText(name) and isSelectable()).performClick()
      waitForIdle()
    }
  }

  @Test
  fun keepsItsSizeInEverySectionOnALargeScreen() = runComposeUiTest {
    visitAllSections(DpSize(1600.dp, 1000.dp))

    assertThat(sizes).isEmpty()
  }

  @Test
  fun keepsItsSizeInEverySectionWhereTheTallestScrolls() = runComposeUiTest {
    visitAllSections(DpSize(1280.dp, 480.dp))

    assertThat(sizes).isEmpty()
  }

  @Test
  fun keepsItsSizeWhenTheModeChoiceDisablesTheEffects() = runComposeUiTest {
    visitAllSections(DpSize(1600.dp, 1000.dp))
    onNode(hasText("Display") and isSelectable()).performClick()

    onNode(hasText("Classic") and isSelectable()).performClick()
    waitForIdle()

    assertThat(sizes).isEmpty()
  }
}
