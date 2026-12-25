package micropolisj.presentation.compose.settings

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class SettingsBestCityTest {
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

  private fun ComposeUiTest.press(name: String) {
    onNodeWithText(name).performScrollTo().performClick()
  }

  @Test
  fun switchesTheComparisonWithTheBestCityOff() = runComposeUiTest {
    setContent {
      SettingsContent(GameOptions.defaults(), onSave = { saved.add(it) }, onCancel = {})
    }

    press("Compare With My Best City")
    onNodeWithText("Save").performClick()

    assertThat(saved.single().compareWithBestCity()).isFalse()
  }
}
