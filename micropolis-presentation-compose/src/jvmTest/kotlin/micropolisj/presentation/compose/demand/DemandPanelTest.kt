package micropolisj.presentation.compose.demand

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** How the player opens and closes the explanation of the demand. */
@OptIn(ExperimentalTestApi::class)
class DemandPanelTest {
  private val demand = jobless()

  @Test
  fun staysOpenForAsLongAsTheGaugeHasTheFocus() = runComposeUiTest {
    setContent { ShownGauge(demand) }

    gauge().requestFocus()
    mainClock.advanceTimeBy(60_000)

    panel().assertTextContains(FEW_JOBS_LINE, substring = true)
  }

  @Test
  fun opensWithAClick() = runComposeUiTest {
    setContent { ShownGauge(demand) }

    gauge().performClick()

    panel().assertTextContains(FEW_JOBS_LINE, substring = true)
  }

  @Test
  fun opensUnderThePointer() = runComposeUiTest {
    setContent { ShownGauge(demand) }

    gauge().performMouseInput { moveTo(center) }

    panel().assertTextContains(FEW_JOBS_LINE, substring = true)
  }

  @Test
  fun stillOpensTheEvaluationWithAClick() = runComposeUiTest {
    val clicks = mutableListOf<String>()
    setContent { ShownGauge(demand) { clicks.add("open") } }

    gauge().performClick()

    assertThat(clicks).hasSize(1)
  }

  @Test
  fun closesWithEscape() = runComposeUiTest {
    setContent { ShownGauge(demand) }
    gauge().requestFocus()

    gauge().performKeyInput { pressKey(Key.Escape) }

    panel().assertDoesNotExist()
  }

  @Test
  fun opensAgainWithEnterAfterEscape() = runComposeUiTest {
    setContent { ShownGauge(demand) }
    gauge().requestFocus()
    gauge().performKeyInput { pressKey(Key.Escape) }

    gauge().performKeyInput { pressKey(Key.Enter) }

    panel().assertExists()
  }

  @Test
  fun leavesTheGaugeAsLargeAsItIs() = runComposeUiTest {
    setContent { Column { ShownGauge(demand) } }
    val closed = gauge().fetchSemanticsNode().boundsInRoot

    gauge().requestFocus()

    assertThat(gauge().fetchSemanticsNode().boundsInRoot).isEqualTo(closed)
  }

  @Test
  fun opensForAPlayerWhoTabsToTheGauge() = runComposeUiTest {
    setContent {
      Column {
        Box(Modifier.size(10.dp).testTag("before").focusable())
        ShownGauge(demand)
      }
    }
    onNodeWithTag("before").requestFocus()

    onNodeWithTag("before").performKeyInput { pressKey(Key.Tab) }

    panel().assertExists()
  }

  @Test
  fun tellsTheScreenReaderTheSameLine() = runComposeUiTest {
    setContent { ShownGauge(demand) }

    val spoken =
      gauge().fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()

    assertThat(spoken).contains(FEW_JOBS_LINE)
  }
}
