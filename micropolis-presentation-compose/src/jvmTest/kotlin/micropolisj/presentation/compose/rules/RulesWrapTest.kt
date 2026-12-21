package micropolisj.presentation.compose.rules

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import java.util.Locale
import java.util.ResourceBundle
import micropolisj.presentation.client.rules.RuleGroup
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** No group name, title or hint wraps in English at the default interface size. */
@OptIn(ExperimentalTestApi::class)
class RulesWrapTest {
  private val ENGLISH: ResourceBundle =
    ResourceBundle.getBundle("strings.GuiStrings", Locale.ENGLISH)

  /** The texts on screen that take more than one line. */
  private fun ComposeUiTest.wrappedTexts(): List<String> =
    onAllNodes(
        SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
        useUnmergedTree = true,
      )
      .fetchSemanticsNodes()
      .mapNotNull { node ->
        val layouts = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        val text = node.config.getOrNull(SemanticsProperties.Text)?.joinToString()
        text.takeIf { layouts.any { it.lineCount > 1 } }
      }

  private fun ComposeUiTest.wrappedTextsOfEveryGroup(): List<String> =
    RuleGroup.entries.flatMap { group ->
      onNode(isSelectable() and hasText(ENGLISH.getString(group.textKey))).performClick()
      waitForIdle()
      wrappedTexts()
    }

  @Test
  fun wrapsNoTextOfAnyGroup() = runComposeUiTest {
    showRules()

    assertThat(wrappedTextsOfEveryGroup()).isEmpty()
  }

  @Test
  fun wrapsNoSearchResult() = runComposeUiTest {
    showRules()
    onNodeWithContentDescription("Search All Rules").performTextInput("e")

    assertThat(wrappedTexts()).isEmpty()
  }
}
