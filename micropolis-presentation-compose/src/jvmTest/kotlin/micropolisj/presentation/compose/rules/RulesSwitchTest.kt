package micropolisj.presentation.compose.rules

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertAll
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.gameplay.setting.CityRule
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The switches, the buttons for all rules of the group and the footer. */
@OptIn(ExperimentalTestApi::class)
class RulesSwitchTest {
  @Test
  fun showsARuleThatIsOffAsOff() = runComposeUiTest {
    showRules(rules = setOf(CityRule.CHEAPEST_ROUTES))

    onNode(isToggleable() and hasText("Visits Let Shops and Industry Grow")).assert(isOff())
  }

  @Test
  fun showsARuleThatIsOnAsOn() = runComposeUiTest {
    showRules(rules = setOf(CityRule.VISITS_DRIVE_GROWTH))

    onNode(isToggleable() and hasText("Visits Let Shops and Industry Grow")).assert(isOn())
  }

  @Test
  fun switchesARuleOnWithAClick() = runComposeUiTest {
    showRules(rules = emptySet())

    onNode(isToggleable() and hasText("Visits Let Shops and Industry Grow")).performClick()

    onNode(isToggleable() and hasText("Visits Let Shops and Industry Grow")).assert(isOn())
  }

  @Test
  fun allOffSwitchesOffTheRulesOfTheGroup() = runComposeUiTest {
    showRules()

    onNodeWithText("All Off").performClick()

    onAllNodes(isToggleable()).assertAll(isOff())
  }

  @Test
  fun allOnSwitchesOnTheRulesOfTheGroup() = runComposeUiTest {
    showRules(rules = emptySet())

    onNodeWithText("All On").performClick()

    onAllNodes(isToggleable()).assertAll(isOn())
  }

  @Test
  fun allOffLeavesTheRulesOfOtherGroups() = runComposeUiTest {
    val outcome = RulesOutcome()
    showRules(outcome)
    onNodeWithText("All Off").performClick()

    onNodeWithText("Save").performClick()

    assertThat(outcome.saved).contains(CityRule.CHEAPEST_ROUTES)
  }

  @Test
  fun allOffSwitchesOffOnlyTheSearchHitsWhileSearching() = runComposeUiTest {
    val outcome = RulesOutcome()
    showRules(outcome)
    onNodeWithContentDescription("Search All Rules").performTextInput("woods")
    onNodeWithText("All Off").performClick()

    onNodeWithText("Save").performClick()

    assertThat(outcome.saved).hasSize(CityRule.entries.size - 1)
  }

  @Test
  fun allRulesOffSwitchesOffEveryGroup() = runComposeUiTest {
    val outcome = RulesOutcome()
    showRules(outcome)
    onNodeWithText("All Rules Off").performClick()

    onNodeWithText("Save").performClick()

    assertThat(outcome.saved).isEmpty()
  }

  @Test
  fun allRulesOnSwitchesOnEveryGroup() = runComposeUiTest {
    val outcome = RulesOutcome()
    showRules(outcome, rules = emptySet())
    onNode(hasText("Disasters") and isSelectable()).performClick()
    onNodeWithText("All Rules On").performClick()

    onNodeWithText("Save").performClick()

    assertThat(outcome.saved).containsExactlyInAnyOrder(*CityRule.entries.toTypedArray())
  }

  @Test
  fun savesTheEditedRulesAndCloses() = runComposeUiTest {
    val outcome = RulesOutcome()
    showRules(outcome, rules = emptySet())
    onNode(isToggleable() and hasText("Visits Let Shops and Industry Grow")).performClick()

    onNodeWithText("Save").performClick()

    assertThat(outcome.saved).containsExactly(CityRule.VISITS_DRIVE_GROWTH)
  }

  @Test
  fun cancelsWithoutSaving() = runComposeUiTest {
    val outcome = RulesOutcome()
    showRules(outcome, rules = emptySet())
    onNodeWithText("All On").performClick()

    onNodeWithText("Cancel").performClick()

    assertThat(outcome.saved).isNull()
  }
}
