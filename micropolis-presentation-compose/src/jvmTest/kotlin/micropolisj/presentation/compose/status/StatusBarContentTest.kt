package micropolisj.presentation.compose.status

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val TEXTS =
  StatusTexts(
    cityName = "Bruce",
    dateLabel = "Date:",
    date = "Jan 1900",
    fundsLabel = "Funds:",
    funds = "$20,000",
    fundsDescription = "Open the Budget, Funds $20,000",
    cashFlow = "+$100/year",
    cashFlowDescription = "Change in the last year: +$100",
    populationLabel = "Population:",
    population = "1,234",
    openBudget = "Open the Budget",
    speedLabel = "Speed",
    slots = StatusSlots(emptyList(), emptyList(), emptyList(), emptyList()),
  )

@OptIn(ExperimentalTestApi::class)
class StatusBarContentTest {
  private val budgetOpened = mutableListOf<String>()
  private val chosen = mutableListOf<String>()

  private fun speeds(selected: String) =
    listOf("Paused", "Normal", "Fast").mapIndexed { index, name ->
      SpeedChoice(name, index, name == selected) { chosen.add(name) }
    }

  private fun ComposeUiTest.show(texts: StatusTexts = TEXTS, selected: String = "Normal") =
    setContent {
      StatusBarContent(texts, speeds(selected), ImageBitmap(1, 1)) { budgetOpened.add("opened") }
    }

  @Test
  fun showsTheDateFundsAndPopulation() = runComposeUiTest {
    show()

    onNodeWithText("Jan 1900").assertExists()
    onNodeWithText("1,234").assertExists()
    onNodeWithText("$20,000").assertTextEquals("$20,000")
  }

  @Test
  fun showsTheNameOfTheCity() = runComposeUiTest {
    show()

    onNodeWithText("Bruce").assertTextEquals("Bruce")
  }

  @Test
  fun showsNoNameForACityWithoutOne() = runComposeUiTest {
    show(TEXTS.copy(cityName = ""))

    assertThat(onAllNodesWithTextCount("Bruce")).isZero()
  }

  @Test
  fun aClickOnTheFundsOpensTheBudget() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Open the Budget, Funds $20,000").performClick()

    assertThat(budgetOpened).hasSize(1)
  }

  @Test
  fun aClickOnTheBudgetIconOpensTheBudget() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Open the Budget").performClick()

    assertThat(budgetOpened).hasSize(1)
  }

  @Test
  fun eachSpeedButtonReportsItsSpeed() = runComposeUiTest {
    show()

    listOf("Paused", "Normal", "Fast").forEach { onNodeWithContentDescription(it).performClick() }

    assertThat(chosen).containsExactly("Paused", "Normal", "Fast")
  }

  @Test
  fun announcesTheChosenSpeedAsSelected() = runComposeUiTest {
    show(selected = "Fast")

    onNodeWithContentDescription("Fast").assertIsSelected()
  }

  @Test
  fun announcesTheOtherSpeedsAsNotSelected() = runComposeUiTest {
    show(selected = "Fast")

    onNodeWithContentDescription("Normal").assertIsNotSelected()
  }

  @Test
  fun groupsTheSpeedButtonsUnderTheirLabel() = runComposeUiTest {
    show()

    onNodeWithContentDescription("Speed").assertExists()
  }
}

@OptIn(ExperimentalTestApi::class)
private fun ComposeUiTest.onAllNodesWithTextCount(text: String): Int =
  onAllNodesWithText(text).fetchSemanticsNodes().size
