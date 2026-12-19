package micropolisj.presentation.compose.newcity

import androidx.compose.material3.Text
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * The new map is one entry of the list beside the recent cities, and the right side shows what is
 * selected: the map with its difficulty, or the city.
 */
@OptIn(ExperimentalTestApi::class)
class NewCityNewMapTest {
  private val calls = mutableListOf<String>()

  private fun ComposeUiTest.show(selected: Int) = setContent {
    NewCityContent(
      NewCityView(0, false, false, "", false, RECENT, selected),
      TEXTS,
      NewCityHandlers(
        onPrevious = {},
        onNext = {},
        onSelectLevel = {},
        onFound = { calls.add("found") },
        onContinue = { calls.add("continue") },
        onLoad = {},
        onSamples = {},
        onScenarios = {},
        onSettings = {},
        onOpenManual = { true },
        onCancel = {},
        onDismiss = {},
        onSelectRecent = { calls.add("select $it") },
      ),
      cityPreview = { Text("city $it") },
    ) {
      Text("the map")
    }
  }

  @Test
  fun aNewMapIsOneClickAway() = runComposeUiTest {
    show(selected = 0)

    onNode(hasText("New Map") and hasClickAction()).performClick()
    mainClock.advanceTimeBy(DOUBLE_CLICK_WAIT)

    assertThat(calls).containsExactly("select -1")
  }

  @Test
  fun showsTheSelectedCityInsteadOfTheNewMap() = runComposeUiTest {
    show(selected = 1)

    onNodeWithText("city 1").assertExists()
  }

  @Test
  fun offersTheDifficultyOnlyForANewMap() = runComposeUiTest {
    show(selected = 0)

    onNodeWithText("Difficulty").assertDoesNotExist()
  }

  @Test
  fun showsTheNewMapWhenItIsSelected() = runComposeUiTest {
    show(selected = -1)

    onNodeWithText("the map").assertExists()
  }

  @Test
  fun aDoubleClickOnTheNewMapFoundsTheCity() = runComposeUiTest {
    show(selected = -1)

    onNode(hasText("New Map") and hasClickAction()).performTouchInput { doubleClick() }

    assertThat(calls).contains("found")
  }

  @Test
  fun thePrimaryButtonFoundsTheSelectedNewMap() = runComposeUiTest {
    show(selected = -1)

    onNodeWithText("Found City on This Map").performClick()

    assertThat(calls).containsExactly("found")
  }
}
