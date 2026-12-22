package micropolisj.presentation.compose.rules

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.presentation.client.rules.RuleGroup
import org.junit.jupiter.api.Test

/** The groups at the left show the rules of the one that is chosen. */
@OptIn(ExperimentalTestApi::class)
class RulesGroupsTest {
  @Test
  fun choosesTheFirstGroupAtFirst() = runComposeUiTest {
    showRules()

    onNode(hasText("Growth") and isSelectable()).assertIsSelected()
  }

  @Test
  fun showsTheRulesOfTheFirstGroup() = runComposeUiTest {
    showRules()

    onNodeWithText("Visits Let Shops and Industry Grow").assertExists()
  }

  @Test
  fun showsOneSwitchForEachRuleOfTheGroup() = runComposeUiTest {
    showRules()

    onAllNodes(isToggleable()).assertCountEquals(RuleGroup.GROWTH.rules.size)
  }

  @Test
  fun showsTheRulesOfAnotherGroupWhenItIsChosen() = runComposeUiTest {
    showRules()

    onNode(hasText("Disasters") and isSelectable()).performClick()

    onNodeWithText("Earthquakes Open a Notice").assertExists()
  }

  @Test
  fun hidesTheRulesOfTheGroupThatIsLeft() = runComposeUiTest {
    showRules()

    onNode(hasText("Disasters") and isSelectable()).performClick()

    onNodeWithText("Visits Let Shops and Industry Grow").assertDoesNotExist()
  }

  @Test
  fun marksTheChosenGroup() = runComposeUiTest {
    showRules()

    onNode(hasText("City Services") and isSelectable()).performClick()

    onNode(hasText("City Services") and isSelectable()).assertIsSelected()
  }

  @Test
  fun headsTheRulesWithTheNameOfTheGroup() = runComposeUiTest {
    showRules()

    onAllNodesWithText("Growth").assertCountEquals(2)
  }

  @Test
  fun namesTheListOfGroupsForAScreenReader() = runComposeUiTest {
    showRules()

    onNodeWithContentDescription("Rule Groups").assertExists()
  }
}
