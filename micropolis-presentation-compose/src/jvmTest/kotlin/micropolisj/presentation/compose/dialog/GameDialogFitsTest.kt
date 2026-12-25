package micropolisj.presentation.compose.dialog

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import java.time.Instant
import java.util.Optional
import java.util.Random
import java.util.concurrent.CompletableFuture
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.CityRule
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.budget.BudgetForm
import micropolisj.presentation.client.goal.GoalBoard
import micropolisj.presentation.client.newcity.GeneratedMaps
import micropolisj.presentation.client.newcity.NewCityActions
import micropolisj.presentation.client.newcity.NewCityChooser
import micropolisj.presentation.client.newcity.RecentCity
import micropolisj.presentation.compose.budget.showBudgetDialog
import micropolisj.presentation.compose.goal.showGoalsDialog
import micropolisj.presentation.compose.newcity.NewCityLesson
import micropolisj.presentation.compose.newcity.NewCityParts
import micropolisj.presentation.compose.newcity.NewCityTutorial
import micropolisj.presentation.compose.newcity.challengeOffer
import micropolisj.presentation.compose.newcity.showNewCityDialog
import micropolisj.presentation.compose.newcity.weeklyOffer
import micropolisj.presentation.compose.rules.showRulesDialog
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The dialogs of a city fit a small screen at the largest interface size (DialogFitsTest). */
@OptIn(ExperimentalTestApi::class)
class GameDialogFitsTest {
  private val host = DialogHost()

  @Test
  fun theBudgetFits() = runComposeUiTest {
    val city = City(Random(SEED))
    val form = BudgetForm.from(city.budget, city.budgetNumbers, city.settings)
    showBudgetDialog(host, form, InterfaceTheme.LIGHT, LARGEST_INTERFACE_SIZE)
    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }

  @Test
  fun theNewCityChoiceFits() = runComposeUiTest {
    val chooser =
      NewCityChooser(
        GeneratedMaps({ City(Random(SEED)) }, { GameMode.CLASSIC }, { _, _ -> }, { SEED }),
        0,
        true,
      ) {}
    val done = CompletableFuture.completedFuture(true)
    val actions = NewCityActions({}, {}, {}, { done }, {})
    showNewCityDialog(host, InterfaceTheme.LIGHT, LARGEST_INTERFACE_SIZE, { "" }) {
      NewCityParts(
        chooser,
        true,
        actions,
        NewCityTutorial(
          false,
          listOf(NewCityLesson("tutorial.money", false, { City(Random(SEED)).mapSource }) {}),
          0,
        ),
        listOf(RecentCity("My City.cty", "My City", Instant.EPOCH)),
        { done },
        { false },
        weeklyOffer(),
        challengeOffer(),
      ) {
        0
      }
    }
    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }

  @Test
  fun theRulesFit() = runComposeUiTest {
    showRulesDialog(host, InterfaceTheme.LIGHT, LARGEST_INTERFACE_SIZE, CityRule.entries.toSet()) {}
    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }

  @Test
  fun theGoalsFit() = runComposeUiTest {
    val city = City(Random(SEED))
    val board = GoalBoard(city.settings, { Optional.empty() }, city.cityEvents)
    showGoalsDialog(host, InterfaceTheme.LIGHT, LARGEST_INTERFACE_SIZE, board) { _, _ -> }
    showOnASmallScreen(host)

    assertThat(showsThePrimaryButton()).isTrue()
  }

  private companion object {
    const val SEED = 7L
  }
}
