package micropolisj.presentation.compose

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import java.util.ResourceBundle
import micropolisj.gameplay.City
import micropolisj.presentation.client.evaluation.EvaluationModel
import micropolisj.presentation.client.notification.MessageLog
import micropolisj.presentation.compose.evaluation.EvaluationScreen
import micropolisj.presentation.compose.messages.MessagesScreen
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The content that stays composed shows the new texts when the language of the game changes. */
@OptIn(ExperimentalTestApi::class)
class GuiLanguageTest {
  private val before = Locale.getDefault()
  private val city = City(Random(1))
  private val model = EvaluationModel(city.evaluation) { city.settings.options.gameLevel() }
  private val language = mutableStateOf(Locale.ENGLISH)

  @BeforeEach
  fun startInEnglish() {
    Locale.setDefault(Locale.ENGLISH)
  }

  @AfterEach
  fun restoreTheLocale() {
    Locale.setDefault(before)
  }

  // the game changes the default locale first, and then tells the window
  private fun switchToGerman() {
    Locale.setDefault(Locale.GERMAN)
    language.value = Locale.GERMAN
  }

  private fun german(key: String): String =
    ResourceBundle.getBundle("strings.GuiStrings", Locale.GERMAN).getString(key)

  @Test
  fun aLabelOfTheContentSwitchesLanguage() = runComposeUiTest {
    setContent { GuiLanguage(language.value) { EvaluationScreen(model, city.cityEvents) } }

    switchToGerman()
    waitForIdle()

    onNodeWithText(german("public-opinion-1")).assertExists()
  }

  @Test
  fun aTextTheModelFormattedIsReadAgain() = runComposeUiTest {
    setContent { GuiLanguage(language.value) { EvaluationScreen(model, city.cityEvents) } }

    switchToGerman()
    waitForIdle()

    onNodeWithText(model.cityClassText).assertExists()
  }

  @Test
  fun aLineOfTheLogSwitchesLanguageWhenTheLogSaysSo() = runComposeUiTest {
    val log = MessageLog()
    log.appendCityMessage(micropolisj.gameplay.event.MicropolisMessage.NEED_ROADS, null)
    setContent { GuiLanguage(language.value) { MessagesScreen(log) } }

    switchToGerman()
    log.languageChanged()
    waitForIdle()

    onNodeWithText(log.lines()[0].text()).assertExists()
  }
}
