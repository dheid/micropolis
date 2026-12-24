package micropolisj.presentation.compose.settings

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The switch of the interface sounds in the settings. */
@OptIn(ExperimentalTestApi::class)
class SettingsInterfaceSoundsTest {
  private val saved = mutableListOf<GameOptions>()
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

  @Test
  fun switchesTheInterfaceSoundsOff() = runComposeUiTest {
    setContent {
      SettingsContent(GameOptions.defaults(), onSave = { saved.add(it) }, onCancel = {})
    }
    onNode(hasText("Audio") and isSelectable()).performClick()

    onNodeWithText("Interface Sounds").performClick()
    onNodeWithText("Save").performClick()

    assertThat(saved.single().interfaceSounds()).isFalse()
  }
}
