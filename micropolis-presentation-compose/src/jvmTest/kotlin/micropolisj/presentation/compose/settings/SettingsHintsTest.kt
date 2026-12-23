package micropolisj.presentation.compose.settings

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.presentation.client.setting.GameOptions
import micropolisj.presentation.client.setting.SettingsChoice
import micropolisj.presentation.compose.dialog.DialogHost
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

private const val AGAIN = "Show Hints Again"

@OptIn(ExperimentalTestApi::class)
class SettingsHintsTest {
  private val saved = mutableListOf<GameOptions>()
  private var again = 0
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

  private fun ComposeUiTest.comfort() {
    onNode(hasText("Comfort and Access") and isSelectable()).performClick()
  }

  private fun ComposeUiTest.show() {
    setContent {
      SettingsContent(
        GameOptions.defaults(),
        onSave = { saved.add(it) },
        onCancel = {},
        onShowHintsAgain = { again++ },
      )
    }
    comfort()
  }

  private fun ComposeUiTest.press(name: String) {
    onNodeWithText(name).performClick()
  }

  @Test
  fun showsTheSwitchOfTheHints() = runComposeUiTest {
    show()

    onNodeWithText("First-Time Hints").assertIsOn()
  }

  @Test
  fun switchesTheHintsOff() = runComposeUiTest {
    show()

    press("First-Time Hints")
    press("Save")

    assertThat(saved.single().hints()).isFalse()
  }

  @Test
  fun asksToShowTheHintsAgainOnSave() = runComposeUiTest {
    show()

    onNodeWithText(AGAIN).performScrollTo().performClick()
    press("Save")

    assertThat(again).isEqualTo(1)
  }

  @Test
  fun keepsTheHintsReadWhenThePlayerCancels() = runComposeUiTest {
    show()

    onNodeWithText(AGAIN).performScrollTo().performClick()
    press("Cancel")

    assertThat(again).isZero()
  }

  @Test
  fun asksNothingOfTheHintsWhenThePlayerOnlySaves() = runComposeUiTest {
    show()

    press("Save")

    assertThat(again).isZero()
  }

  @Test
  fun saysThatTheHintsComeBackOnceSaved() = runComposeUiTest {
    show()

    onNodeWithText(AGAIN).performScrollTo().performClick()

    onNodeWithText("Read hints appear again once you save.").assertIsDisplayed()
  }

  @Test
  fun handsTheWishToSeeTheHintsAgainOutOfTheDialog() = runComposeUiTest {
    val host = DialogHost()
    var choice: SettingsChoice? = null
    showSettingsDialog(host, GameOptions.defaults(), 1f) { choice = it }
    setContent { host.dialogs().single().Content() }
    comfort()

    onNodeWithText(AGAIN).performScrollTo().performClick()
    press("Save")

    assertThat(choice?.showHintsAgain()).isTrue()
  }
}
