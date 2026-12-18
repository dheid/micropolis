package micropolisj.presentation.compose.status

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val SLOTS =
  StatusSlots(
    dates = listOf("May 8888", "Sep 8888"),
    funds = listOf("$-2,147,483,648"),
    cashFlows = listOf("▼ −$2,147,483,647/Year"),
    populations = listOf("888,888,888"),
  )

private val SHORT =
  StatusTexts(
    cityName = "Bruce",
    dateLabel = "Date:",
    date = "Jan 1900",
    fundsLabel = "Funds:",
    funds = "$1",
    fundsDescription = "Funds",
    cashFlow = "$0/Year",
    cashFlowDescription = "Change",
    populationLabel = "Population:",
    population = "1",
    openBudget = "Open the Budget",
    speedLabel = "Speed",
    slots = SLOTS,
  )

private val LONG =
  SHORT.copy(
    date = "Sep 8888",
    funds = "$-2,147,483,648",
    cashFlow = "▼ −$2,147,483,647/Year",
    population = "888,888,888",
  )

@OptIn(ExperimentalTestApi::class)
class StatusBarSteadinessTest {
  private val texts = mutableStateOf(SHORT)

  private fun ComposeUiTest.show() = setContent {
    MicropolisTheme(InterfaceTheme.LIGHT) {
      Box(Modifier.requiredWidth(STATUS_BAR_WIDTH.dp)) {
        StatusBarContent(
          texts.value,
          listOf(SpeedChoice("Fast", 2, false) {}),
          ImageBitmap(30, 30),
        ) {}
      }
    }
  }

  private fun ComposeUiTest.leftsBeforeAndAfter(description: String): List<Float> {
    show()
    val left = {
      onNodeWithContentDescription(description).getUnclippedBoundsInRoot().left.value
    }
    val before = left()
    texts.value = LONG
    waitForIdle()
    return listOf(before, left())
  }

  @Test
  fun keepsTheCashFlowInPlaceWhileTheValuesBeforeItGrow() = runComposeUiTest {
    assertThat(leftsBeforeAndAfter("Change").distinct()).hasSize(1)
  }

  @Test
  fun keepsTheSpeedsInPlaceWhileTheValuesGrow() = runComposeUiTest {
    assertThat(leftsBeforeAndAfter("Fast").distinct()).hasSize(1)
  }

  @Test
  fun keepsTheBudgetIconInPlaceWhileTheValuesGrow() = runComposeUiTest {
    assertThat(leftsBeforeAndAfter("Open the Budget").distinct()).hasSize(1)
  }
}
