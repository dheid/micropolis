package micropolisj.presentation.compose.newcity

import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SAVED = "Saved Yesterday, 12:25 PM"

private val LONG_RECENT =
  listOf(
    RecentCityRow("city1", SAVED, "Apr 1904"),
    RecentCityRow("city2", "Saved Dec 12, 2026", "Aug 1902"),
  )

/** The rows of the recent cities keep each line on one line. */
@OptIn(ExperimentalTestApi::class)
class NewCityRecentRowsTest {
  private fun ComposeUiTest.show() = setContent {
    MicropolisTheme(InterfaceTheme.LIGHT) {
      NewCityContent(
        // another city chosen, so that the time of saving shows only in its row
        NewCityView(0, false, false, "", false, LONG_RECENT, 1),
        TEXTS,
        NewCityHandlers(
          onPrevious = {},
          onNext = {},
          onSelectLevel = {},
          onFound = {},
          onContinue = {},
          onLoad = {},
          onSamples = {},
          onScenarios = {},
          onSettings = {},
          onOpenManual = { true },
          onCancel = {},
          onDismiss = {},
          onSelectRecent = {},
        ),
      ) {
        Text("the map")
      }
    }
  }

  @Test
  fun keepsTheTimeOfSavingOnOneLine() = runComposeUiTest {
    show()
    val layouts = mutableListOf<TextLayoutResult>()

    onNodeWithText(SAVED, substring = true, useUnmergedTree = true)
      .fetchSemanticsNode()
      .config[SemanticsActions.GetTextLayoutResult]
      .action
      ?.invoke(layouts)

    assertThat(layouts.single().lineCount).isEqualTo(1)
  }
}
