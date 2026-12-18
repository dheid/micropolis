package micropolisj.presentation.compose

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import org.junit.jupiter.api.Test

/** The scenario dialog is as large as its window, however long a briefing is. */
@OptIn(ExperimentalTestApi::class)
class ScenarioContentSizeTest {
  @Test
  fun keepsTheStartButtonInTheDialogOfALongBriefing() = runComposeUiTest {
    val briefing = (1..LINES).joinToString("\n") { "briefing line $it" }
    setContent {
      Themed(InterfaceTheme.LIGHT, 1f) {
        Box(Modifier.size(SCENARIO_DIALOG_SIZE.width.dp, SCENARIO_DIALOG_SIZE.height.dp)) {
          ScenarioContent(
            listOf(ScenarioItem("Dullsville", "Facts", "Goal", briefing)),
            ScenarioTexts("Scenarios", "Map Preview", "Start", "Cancel"),
            {},
            {},
          ) {}
        }
      }
    }

    onNodeWithText("Start").assertIsDisplayed()
  }

  private companion object {
    const val LINES = 60
  }
}
