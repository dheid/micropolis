package micropolisj.presentation.compose

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The controls of the settings show where the focus is. */
@OptIn(ExperimentalTestApi::class)
class SettingsFocusTest {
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

  private fun ComposeUiTest.show() = setContent {
    SettingsContent(GameOptions.defaults(), onSave = {}, onCancel = {})
  }

  @Test
  fun ringsACheckBox() = runComposeUiTest {
    show()

    assertThat(onNodeWithText("Sound").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsARadioButton() = runComposeUiTest {
    show()

    assertThat(onNodeWithText("Easy").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsADropdown() = runComposeUiTest {
    show()

    assertThat(onNodeWithContentDescription("Color Theme").showsFocusRing()).isTrue()
  }
}
