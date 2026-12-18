package micropolisj.presentation.compose.status

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.compose.showsFocusRing
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val TEXTS =
  StatusTexts(
    cityName = "",
    dateLabel = "Date:",
    date = "Jan 1900",
    fundsLabel = "Funds:",
    funds = "$20,000",
    fundsDescription = "Funds $20,000",
    cashFlow = "+$100/year",
    cashFlowDescription = "Change +$100",
    populationLabel = "Population:",
    population = "1,234",
    openBudget = "Open the Budget",
    speedLabel = "Speed",
    slots = StatusSlots(emptyList(), emptyList(), emptyList(), emptyList()),
  )

@OptIn(ExperimentalTestApi::class)
class StatusBarAccessibilityTest {
  private fun ComposeUiTest.show() = setContent {
    StatusBarContent(TEXTS, listOf(SpeedChoice("Fast", 2, false) {}), ImageBitmap(1, 1)) {}
  }

  @Test
  fun readsTheDateWithItsLabel() = runComposeUiTest {
    show()

    onNodeWithText("Jan 1900").assertTextEquals("Date:", "Jan 1900")
  }

  @Test
  fun readsThePopulationWithItsLabel() = runComposeUiTest {
    show()

    onNodeWithText("1,234").assertTextEquals("Population:", "1,234")
  }

  @Test
  fun ringsAFocusedSpeedButton() = runComposeUiTest {
    show()

    assertThat(onNodeWithContentDescription("Fast").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsTheFocusedFunds() = runComposeUiTest {
    show()

    assertThat(onNodeWithContentDescription("Funds $20,000").showsFocusRing()).isTrue()
  }

  @Test
  fun ringsTheFocusedBudgetIcon() = runComposeUiTest {
    show()

    assertThat(onNodeWithContentDescription("Open the Budget").showsFocusRing()).isTrue()
  }
}
