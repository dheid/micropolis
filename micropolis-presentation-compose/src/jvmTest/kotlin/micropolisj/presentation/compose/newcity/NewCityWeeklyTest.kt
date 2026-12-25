package micropolisj.presentation.compose.newcity

import androidx.compose.material3.Text
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SENTENCE = "Week 3 of 2027, medium difficulty, ten years."

/** The map of the week in the "new city" dialog. */
@OptIn(ExperimentalTestApi::class)
class NewCityWeeklyTest {
  private val calls = mutableListOf<String>()

  private fun ComposeUiTest.show(mapFixed: Boolean) = setContent {
    val view =
      NewCityView(
        1,
        true,
        false,
        "",
        false,
        emptyList(),
        0,
        mapFixed = mapFixed,
        sentence = if (mapFixed) SENTENCE else "",
        best = if (mapFixed) "Your best: 35,000 points" else "",
      )
    val handlers =
      NewCityHandlers(
        {},
        {},
        {},
        {},
        {},
        {},
        {},
        {},
        {},
        { true },
        {},
        {},
        {},
        onToggleWeekly = { calls.add("weekly") },
      )
    NewCityContent(view, TEXTS, handlers) { Text("the map") }
  }

  @Test
  fun offersTheMapOfTheWeek() = runComposeUiTest {
    show(mapFixed = false)

    onNode(hasText("Map of the Week") and hasClickAction()).performClick()

    assertThat(calls).containsExactly("weekly")
  }

  @Test
  fun leadsBackFromTheMapOfTheWeek() = runComposeUiTest {
    show(mapFixed = true)

    onNode(hasText("Back to New Maps") and hasClickAction()).performClick()

    assertThat(calls).containsExactly("weekly")
  }

  @Test
  fun saysWhatIsFixedAndReadsItOutWhenItChanges() = runComposeUiTest {
    show(mapFixed = true)

    onNodeWithText(SENTENCE).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion))
  }

  @Test
  fun tellsTheOwnBest() = runComposeUiTest {
    show(mapFixed = true)

    onNodeWithText("Your best: 35,000 points").assertIsDisplayed()
  }

  @Test
  fun restsThePreviousArrow() = runComposeUiTest {
    show(mapFixed = true)

    onNodeWithContentDescription("Previous Map").assertIsNotEnabled()
  }

  @Test
  fun restsTheNextArrow() = runComposeUiTest {
    show(mapFixed = true)

    onNodeWithContentDescription("Next Map").assertIsNotEnabled()
  }

  @Test
  fun restsTheDifficulty() = runComposeUiTest {
    show(mapFixed = true)

    onNodeWithText("Hard").assertIsNotEnabled()
  }
}
