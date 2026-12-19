package micropolisj.presentation.compose.newcity

import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val DOUBLE_CLICK_WAIT = 1_000L

private val RECENT =
  listOf(
    RecentCityRow("Kobe", "Saved Today, 14:32", "Mar 3338"),
    RecentCityRow("Riverside", "Saved Yesterday, 21:05", "Jun 1957"),
  )

/** The cities played recently, which the dialog offers to continue. */
@OptIn(ExperimentalTestApi::class)
class NewCityRecentTest {
  private val calls = mutableListOf<String>()

  private fun ComposeUiTest.show(recent: List<RecentCityRow> = RECENT, selected: Int = 0) =
    setContent {
      NewCityContent(
        NewCityView(0, false, false, "", false, recent, selected),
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
      ) {
        Text("the map")
      }
    }

  @Test
  fun listsTheRecentCities() = runComposeUiTest {
    show()

    onNodeWithText("Riverside").assertExists()
  }

  @Test
  fun tellsWhenACityWasSaved() = runComposeUiTest {
    show()

    onNode(hasText("Saved Yesterday, 21:05", substring = true)).assertExists()
  }

  @Test
  fun marksTheSelectedCity() = runComposeUiTest {
    show(selected = 1)

    onNode(hasText("Riverside")).assertIsSelected()
  }

  @Test
  fun thePrimaryButtonContinuesTheSelectedCity() = runComposeUiTest {
    show(selected = 1)

    onNodeWithText("Continue “Riverside”").performClick()

    assertThat(calls).containsExactly("continue")
  }

  @Test
  fun foundingStaysOffered() = runComposeUiTest {
    show()

    onNodeWithText("Found City on This Map").performClick()

    assertThat(calls).containsExactly("found")
  }

  @Test
  fun clickingACitySelectsIt() = runComposeUiTest {
    show()

    onNode(hasText("Riverside")).performClick()
    // a click waits whether a second one makes it a double click
    mainClock.advanceTimeBy(DOUBLE_CLICK_WAIT)

    assertThat(calls).containsExactly("select 1")
  }

  @Test
  fun theDownArrowSelectsTheNextCity() = runComposeUiTest {
    show()

    onNode(hasText("Kobe")).requestFocus().performKeyInput {
      pressKey(Key.DirectionDown)
    }

    assertThat(calls).containsExactly("select 1")
  }

  @Test
  fun aDoubleClickContinuesACity() = runComposeUiTest {
    show()

    onNode(hasText("Riverside")).performTouchInput { doubleClick() }

    assertThat(calls).contains("continue")
  }

  @Test
  fun enterOnACityContinuesIt() = runComposeUiTest {
    show()

    onNode(hasText("Kobe")).requestFocus().performKeyInput {
      pressKey(Key.Enter)
    }

    assertThat(calls).containsExactly("continue")
  }
}
