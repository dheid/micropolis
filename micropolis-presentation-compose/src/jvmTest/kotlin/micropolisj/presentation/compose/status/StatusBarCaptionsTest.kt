package micropolisj.presentation.compose.status

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.jupiter.api.Test

private val TEXTS =
  StatusTexts(
    cityName = "Bruce",
    cityRank = "Metropolis · Easy",
    dateLabel = "Date",
    date = "Jan 1900",
    fundsLabel = "Funds",
    funds = "$20,000",
    fundsDescription = "Funds $20,000",
    cashFlowLabel = "Last year",
    cashFlow = "▲ +$100",
    cashFlowDescription = "Gain of the Funds in the Last Year: +$100",
    populationLabel = "Population",
    population = "1,234",
    openBudget = "Open the Budget",
    speedLabel = "Speed",
    slots = StatusSlots(emptyList(), emptyList(), emptyList(), emptyList()),
  )

/** Each value of the status bar has a caption, and the demand sits among them. */
@OptIn(ExperimentalTestApi::class)
class StatusBarCaptionsTest {
  private fun ComposeUiTest.show() = setContent {
    StatusBarContent(
      TEXTS,
      listOf(SpeedChoice("Fast", 2, false) {}),
      demand = { Box(Modifier.testTag("demand")) },
    ) {}
  }

  @Test
  fun readsTheNameWithTheCategoryAndLevel() = runComposeUiTest {
    show()

    onNodeWithText("Bruce").assertTextEquals("Bruce", "Metropolis · Easy")
  }

  @Test
  fun captionsTheChangeOfTheFunds() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Gain of the Funds in the Last Year: +$100")
      .assertTextEquals("Last year", "▲ +$100")
  }

  @Test
  fun showsTheDemandInTheBar() = runComposeUiTest {
    show()

    onNodeWithTag("demand").assertExists()
  }
}
