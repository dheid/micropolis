package micropolisj.presentation.compose.prompt

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.ResourceBundle
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.prompt.PromptSpec
import micropolisj.presentation.client.prompt.PromptSpecs
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.dialog.DialogFrame
import micropolisj.presentation.compose.dialog.DialogHost
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.TestFactory

/**
 * The buttons of the question whether to save keep their labels on one line, also in long languages
 * and at the largest interface size on a small screen.
 */
@OptIn(ExperimentalTestApi::class)
class PromptButtonLabelsTest {
  private fun ComposeUiTest.ask(spec: PromptSpec, locale: Locale, zoom: Float) {
    val host = DialogHost()
    askPrompt(host, spec, "Details", InterfaceTheme.LIGHT, zoom)
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides locale) {
        DialogFrame(DpSize(1280.dp, 800.dp), onPreferredSize = {}) {
          host.dialogs().last().Content()
        }
      }
    }
    waitForIdle()
  }

  private fun ComposeUiTest.linesOf(label: String): Int {
    val layouts = mutableListOf<TextLayoutResult>()
    onNodeWithText(label, useUnmergedTree = true).performSemanticsAction(
      SemanticsActions.GetTextLayoutResult
    ) {
      it(layouts)
    }
    return layouts.single().lineCount
  }

  @TestFactory
  fun keepsEveryButtonLabelOnOneLine(): List<DynamicTest> =
    listOf("en", "de", "es", "fr", "pt-BR").flatMap { language ->
      listOf(1f, 2f).map { zoom ->
        DynamicTest.dynamicTest("$language at $zoom") { assertOneLine(language, zoom) }
      }
    }

  private fun assertOneLine(language: String, zoom: Float) = runComposeUiTest {
    val locale = Locale.forLanguageTag(language)
    val spec = PromptSpecs(ResourceBundle.getBundle("strings.GuiStrings", locale)).saveChanges()

    ask(spec, locale, zoom)

    assertThat(spec.buttons().filter { linesOf(it) > 1 }).isEmpty()
  }
}
