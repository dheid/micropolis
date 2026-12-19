package micropolisj.presentation.compose.settings

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The settings are grouped into sections, of which one is shown at a time. */
@OptIn(ExperimentalTestApi::class)
class SettingsSectionsTest {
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
  fun choosesTheGameSectionFirst() = runComposeUiTest {
    show()

    onNode(hasText("Game") and isSelectable()).assertIsSelected()
  }

  @Test
  fun showsTheOptionsOfTheGameSectionFirst() = runComposeUiTest {
    show()

    onNodeWithText("Allow Undo").assertExists()
  }

  @Test
  fun hidesTheOptionsOfTheOtherSections() = runComposeUiTest {
    show()

    onNodeWithText("Sound").assertDoesNotExist()
  }

  @Test
  fun choosingASectionShowsItsOptions() = runComposeUiTest {
    show()

    onNodeWithText("Display").performClick()

    onNodeWithText("Smooth Scaling").assertExists()
  }

  @Test
  fun choosingASectionMarksIt() = runComposeUiTest {
    show()

    onNodeWithText("Comfort and Access").performClick()

    onNode(hasText("Comfort and Access") and isSelectable()).assertIsSelected()
  }

  @Test
  fun showsTheChosenThemeOnItsDropDown() = runComposeUiTest {
    show()

    onNodeWithText("Display").performClick()

    onNodeWithContentDescription("Color Theme").assert(hasText("Light"))
  }
}
