package micropolisj.presentation.compose.rules

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.jupiter.api.Test

/** A screen reader names the search field, the switches and the groups. */
@OptIn(ExperimentalTestApi::class)
class RulesAccessibilityTest {
  @Test
  fun namesTheSearchField() = runComposeUiTest {
    showRules()

    onNodeWithContentDescription("Search All Rules").assertExists()
  }

  @Test
  fun readsTheHintWithTheTitleOfASwitch() = runComposeUiTest {
    showRules()

    onNode(isToggleable() and hasText("Visits Let Shops and Industry Grow"))
      .assert(hasText("Shops and Factories That Trips Reach Grow More Readily"))
  }

  @Test
  fun marksTheSwitches() = runComposeUiTest {
    showRules()

    onNode(isToggleable() and hasText("Visits Let Shops and Industry Grow"))
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
  }

  @Test
  fun marksTheGroupsAsTabs() = runComposeUiTest {
    showRules()

    onNode(isSelectable() and hasText("Disasters"))
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
  }
}
