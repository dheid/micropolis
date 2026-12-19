package micropolisj.presentation.compose.settings

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.compose.showsFocusRing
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
  fun ringsASwitch() = runComposeUiTest {
    show()

    assertThat(onNodeWithText("Allow Undo").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsASegment() = runComposeUiTest {
    show()

    assertThat(onNodeWithText("Easy").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsADropdown() = runComposeUiTest {
    show()
    onNodeWithText("Display").performClick()

    assertThat(onNodeWithContentDescription("Language (After Restart)").showsFocusRing()).isTrue()
  }
}
