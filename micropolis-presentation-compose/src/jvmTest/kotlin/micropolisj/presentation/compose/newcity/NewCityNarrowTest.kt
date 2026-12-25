package micropolisj.presentation.compose.newcity

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

// what 1280 x 800 at 200 % interface size leaves, and a height below the footer's share of it
private val NARROW = 640.dp
private val LOW = 380.dp
private val WIDE = 800.dp

/** The "new city" dialog where there is no room for both of its sides. */
@OptIn(ExperimentalTestApi::class)
class NewCityNarrowTest {
  private fun ComposeUiTest.show(width: Dp, selected: Int = NEW_MAP_ENTRY) = setContent {
    val view =
      NewCityView(
        0,
        false,
        false,
        "",
        true,
        listOf(RecentCityRow("My City", "today", "Jan 1900")),
        selected,
        lessons = listOf(LessonRow("Money", "Taxes and budget", false)),
      )
    val handlers = NewCityHandlers({}, {}, {}, {}, {}, {}, {}, {}, {}, { true }, {}, {}, {})
    Box(Modifier.requiredSize(width, LOW)) {
      NewCityContent(view, TEXTS, handlers, cityPreview = { Text("the city") }) {
        Text("the map")
      }
    }
  }

  private fun ComposeUiTest.endOfTheChoices() =
    onNodeWithText("Settings").getUnclippedBoundsInRoot().bottom

  private fun ComposeUiTest.topOf(text: String) =
    onNodeWithText(text).getUnclippedBoundsInRoot().top

  @Test
  fun putsTheMapBelowTheChoices() = runComposeUiTest {
    show(NARROW)

    assertThat(topOf("the map")).isGreaterThan(endOfTheChoices())
  }

  @Test
  fun putsTheRecentCityBelowTheChoices() = runComposeUiTest {
    show(NARROW, 0)

    assertThat(topOf("the city")).isGreaterThan(endOfTheChoices())
  }

  @Test
  fun putsTheTutorialBelowTheChoices() = runComposeUiTest {
    show(NARROW, TUTORIAL_ENTRY)

    assertThat(topOf("About ten minutes each")).isGreaterThan(endOfTheChoices())
  }

  @Test
  fun scrollsToTheDifficulty() = runComposeUiTest {
    show(NARROW)

    onNodeWithText("Hard").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun keepsTheDifficultyInsideTheWindow() = runComposeUiTest {
    show(NARROW)

    val right = onNodeWithText("Hard").getUnclippedBoundsInRoot().right
    val left = onNodeWithText("Found a New City").getUnclippedBoundsInRoot().left

    assertThat(right - left).isLessThan(NARROW)
  }

  @Test
  fun keepsTheSidesBesideEachOtherWhereThereIsRoom() = runComposeUiTest {
    show(WIDE)

    val preview = onNodeWithContentDescription("Map Preview").getUnclippedBoundsInRoot()
    val heading = onNodeWithText("Found a New City").getUnclippedBoundsInRoot()

    assertThat(preview.left - heading.left).isGreaterThan(300.dp)
  }
}
