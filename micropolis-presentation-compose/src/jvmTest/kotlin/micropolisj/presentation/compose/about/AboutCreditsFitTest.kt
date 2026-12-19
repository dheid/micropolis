package micropolisj.presentation.compose.about

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.ResourceBundle
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.dialog.DialogFrame
import micropolisj.presentation.compose.dialog.DialogHost
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val LANGUAGES = listOf("en", "de", "fr", "es", "pt-BR", "sv", "ja", "zh-CN", "hi", "bn")

/** The credits fit their tab in every language, so that the note below them is not cut off. */
@OptIn(ExperimentalTestApi::class)
class AboutCreditsFitTest {
  /** How many pixels of the trademark note the tab cuts off in [language]. */
  private fun cutOff(language: String): Float {
    val locale = Locale.forLanguageTag(language)
    val strings = ResourceBundle.getBundle("strings.GuiStrings", locale)
    var cut = 0f
    runComposeUiTest {
      val host = DialogHost()
      showAboutDialog(host, InterfaceTheme.LIGHT, 1f) { false }
      val dialog = host.dialogs().last()
      setContent {
        CompositionLocalProvider(LocalGuiLocale provides locale) {
          DialogFrame(DpSize(1280.dp, 800.dp), onPreferredSize = {}) { dialog.Content() }
        }
      }
      onNodeWithText(strings.getString("about.tab.credits"))
        .performSemanticsAction(SemanticsActions.OnClick)
      val note = onNodeWithText(strings.getString("about.trademark")).fetchSemanticsNode()
      cut = note.positionInRoot.y + note.size.height - note.boundsInRoot.bottom
    }
    return cut
  }

  @Test
  fun showsTheWholeTrademarkNoteInEveryLanguage() {
    assertThat(LANGUAGES.map(::cutOff)).allSatisfy { assertThat(it).isLessThanOrEqualTo(1f) }
  }
}
