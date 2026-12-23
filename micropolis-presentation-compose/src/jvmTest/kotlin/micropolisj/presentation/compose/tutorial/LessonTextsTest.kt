package micropolisj.presentation.compose.tutorial

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import java.util.Locale
import java.util.ResourceBundle
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.tutorial.lesson.LessonCatalog
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.ThemeValues
import micropolisj.presentation.compose.status.LANGUAGES
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val STEPS = LessonCatalog.ALL.flatMap { it.lesson().steps() }

private val TITLES = STEPS.map { it.titleKey() }

// the instructions and what the card says instead while something is missing
private val INSTRUCTIONS =
  STEPS.flatMap { step -> listOf(step.textKey()) + step.recoveries().map { it.textKey() } }
    .distinct()

// a card of the lesson that shows [words] as its title or as its instruction
@Composable
private fun Card(words: String, asTitle: Boolean) {
  TutorialContent(
    TutorialStep(
      1,
      "",
      if (asTitle) words else "",
      if (asTitle) "" else words,
      null,
      "<",
      ">",
      "x",
    ),
    TutorialStepActions(null, {}, {}),
  )
}

/**
 * The words of the lessons on their card at its full width, 400 dp: two short sentences at most,
 * under a title of one line.
 */
@OptIn(ExperimentalTestApi::class)
class LessonTextsTest {

  /** The lines that each of [keys] takes on the card, in every language. */
  private fun lines(keys: List<String>): Map<String, Int> {
    val lines = mutableMapOf<String, Int>()
    for (language in LANGUAGES) {
      val locale = Locale.forLanguageTag(language)
      val strings = ResourceBundle.getBundle("strings.GuiStrings", locale)
      runComposeUiTest {
        var shown by mutableStateOf(keys.first())
        setContent {
          CompositionLocalProvider(LocalGuiLocale provides locale) {
            ThemeValues(InterfaceTheme.LIGHT) {
              Box(Modifier.requiredSize(400.dp, 600.dp)) {
                Card(strings.getString(shown), shown.endsWith(".title"))
              }
            }
          }
        }
        for (key in keys) {
          shown = key
          val layout = mutableListOf<TextLayoutResult>()
          onNodeWithText(strings.getString(key), useUnmergedTree = true).performSemanticsAction(
            SemanticsActions.GetTextLayoutResult
          ) {
            it(layout)
          }
          lines["$language $key"] = layout.first().lineCount
        }
      }
    }
    return lines
  }

  @Test
  fun keepsEveryTitleOnOneLine() {
    val wrapped = lines(TITLES).filterValues { it > 1 }

    assertThat(wrapped).isEmpty()
  }

  @Test
  fun saysWhatToDoInFiveLinesAtMost() {
    val long = lines(INSTRUCTIONS).filterValues { it > 5 }

    assertThat(long).isEmpty()
  }
}
