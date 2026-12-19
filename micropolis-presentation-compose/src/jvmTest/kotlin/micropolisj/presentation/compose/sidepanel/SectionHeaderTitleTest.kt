package micropolisj.presentation.compose.sidepanel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Wide controls at the end of a header make room for its name instead of breaking it. */
@OptIn(ExperimentalTestApi::class)
class SectionHeaderTitleTest {
  @Test
  fun keepsTheNameOnOneLineBesideWideControls() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.GERMAN) {
        Box(Modifier.width(300.dp)) {
          SectionHeader("side.mini_map", folded = false, onClick = {}) {
            Box(Modifier.width(240.dp))
          }
        }
      }
    }
    val layouts = mutableListOf<TextLayoutResult>()

    onNodeWithText("Minikarte", useUnmergedTree = true)
      .fetchSemanticsNode()
      .config[SemanticsActions.GetTextLayoutResult]
      .action
      ?.invoke(layouts)

    assertThat(layouts.single().lineCount).isEqualTo(1)
  }
}
