package micropolisj.presentation.compose.budget

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import java.util.Random
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.Speed
import micropolisj.presentation.client.budget.BudgetForm
import micropolisj.presentation.client.budget.BudgetModel
import micropolisj.presentation.client.budget.BudgetOptionsModel
import micropolisj.presentation.client.budget.LoanModel
import micropolisj.presentation.client.text.GameFormats
import micropolisj.presentation.client.text.GuiStrings
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.testing.ReleaseProbe
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SEED = 5L
private const val WARM_UP_STEPS = 600
private const val MAX_STEPS = 200_000
private const val YEARS_OF_HISTORY = 3

@OptIn(ExperimentalTestApi::class)
class BudgetScreenTest {
  private var closed = 0

  private fun city(): City {
    val city = City(Random(SEED))
    repeat(WARM_UP_STEPS) { city.simulation.step().animate() }
    return city
  }

  private fun cityWithHistory(): City {
    val city = City(Random(SEED))
    var steps = 0
    while (city.budget.history.size < YEARS_OF_HISTORY && steps++ < MAX_STEPS) {
      city.simulation.step().animate()
    }
    check(city.budget.history.size >= YEARS_OF_HISTORY)
    return city
  }

  private fun ComposeUiTest.show(city: City) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      BudgetScreen(
        BudgetModel(city.budget, city.budgetNumbers, city.settings::getOptions),
        BudgetOptionsModel(city.settings),
        loanOf(city),
        onClose = { closed++ },
      )
    }
  }

  private fun loanOf(city: City): LoanModel =
    BudgetForm.from(city.budget, city.budgetNumbers, city.settings).loan

  private fun text(key: String): String = GuiStrings.STRINGS.getString(key)

  private fun ComposeUiTest.setProgress(name: String, value: Float) {
    onNodeWithContentDescription(name).performSemanticsAction(SemanticsActions.SetProgress) {
      it(value)
    }
  }

  @Test
  fun aChangedTaxRateReachesTheCity() = runComposeUiTest {
    val city = city()
    show(city)

    setProgress(text("budgetdlg.tax_rate_hdr"), 12f)

    assertThat(city.budget.cityTax).isEqualTo(12)
  }

  @Test
  fun aChangedFundingLevelReachesTheCity() = runComposeUiTest {
    val city = city()
    show(city)

    setProgress(text("budgetdlg.road_fund"), 40f)

    assertThat(city.budget.roadPercent).isEqualTo(0.4)
  }

  @Test
  fun eachFundingLevelChangesItsOwnService() = runComposeUiTest {
    val city = city()
    show(city)

    setProgress(text("budgetdlg.fire_fund"), 30f)
    setProgress(text("budgetdlg.police_fund"), 60f)

    assertThat(listOf(city.budget.firePercent, city.budget.policePercent)).containsExactly(0.3, 0.6)
  }

  @Test
  fun showsTheNewValueOfAChangedFundingLevel() = runComposeUiTest {
    show(city())

    setProgress(text("budgetdlg.road_fund"), 40f)

    onNodeWithText("40%").assertIsDisplayed()
  }

  @Test
  fun headsTheBalanceWithTheLastYear() = runComposeUiTest {
    val city = cityWithHistory()
    show(city)

    onNodeWithText(GameFormats.date(city.budget.history[0].cityTime - 1)).assertIsDisplayed()
  }

  @Test
  fun aCityWithoutHistoryShowsTheCashItHas() = runComposeUiTest {
    val city = city()
    show(city)

    onNodeWithText(text("budgetdlg.expected")).assertIsDisplayed()
  }

  @Test
  fun resetTakesBackTheChangedRates() = runComposeUiTest {
    val city = city()
    val originalTax = city.budget.cityTax
    show(city)
    setProgress(text("budgetdlg.tax_rate_hdr"), (originalTax + 3).toFloat())

    onNodeWithText(text("budgetdlg.reset")).performClick()

    assertThat(city.budget.cityTax).isEqualTo(originalTax)
  }

  @Test
  fun resetShowsTheOriginalRatesAgain() = runComposeUiTest {
    val city = city()
    val original = (city.budget.roadPercent * 100).toInt()
    show(city)
    setProgress(text("budgetdlg.road_fund"), 10f)

    onNodeWithText(text("budgetdlg.reset")).performClick()

    onNodeWithContentDescription(text("budgetdlg.road_fund"))
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "$original%"))
  }

  @Test
  fun escapeTakesBackTheChangesAndCloses() = runComposeUiTest {
    val city = city()
    val originalTax = city.budget.cityTax
    show(city)
    setProgress(text("budgetdlg.tax_rate_hdr"), (originalTax + 3).toFloat())

    onNodeWithText(text("budgetdlg.continue")).performKeyInput { pressKey(Key.Escape) }

    assertThat(listOf(city.budget.cityTax, closed)).containsExactly(originalTax, 1)
  }

  @Test
  fun applyKeepsTheChangesAndCloses() = runComposeUiTest {
    val city = city()
    show(city)
    setProgress(text("budgetdlg.tax_rate_hdr"), 11f)

    onNodeWithText(text("budgetdlg.continue")).performClick()

    assertThat(listOf(city.budget.cityTax, closed)).containsExactly(11, 1)
  }

  @Test
  fun applyGivesTheOptionsToTheCity() = runComposeUiTest {
    val city = city()
    val autoBudget = city.settings.options.autoBudget()
    show(city)
    onNodeWithText(text("budgetdlg.auto_budget")).performClick()
    onNodeWithText(text("budgetdlg.pause_game")).performClick()

    onNodeWithText(text("budgetdlg.continue")).performClick()

    assertThat(city.settings.options)
      .extracting({ it.autoBudget() }, { it.simSpeed() })
      .containsExactly(!autoBudget, Speed.PAUSED)
  }

  @Test
  fun theOptionsChangeNothingBeforeApply() = runComposeUiTest {
    val city = city()
    val autoBudget = city.settings.options.autoBudget()
    show(city)

    onNodeWithText(text("budgetdlg.auto_budget")).performClick()

    assertThat(city.settings.options.autoBudget()).isEqualTo(autoBudget)
  }

  @Test
  fun releasesTheCityAfterTheFormLeft() = runComposeUiTest {
    val shown = mutableStateOf<City?>(city())
    setContent {
      shown.value?.let {
        BudgetScreen(
          BudgetModel(it.budget, it.budgetNumbers, it.settings::getOptions),
          BudgetOptionsModel(it.settings),
          loanOf(it),
          onClose = {},
        )
      }
    }
    val probe = ReleaseProbe(checkNotNull(shown.value))

    shown.value = null
    waitForIdle()

    assertThat(probe.isReleased).isTrue()
  }
}
