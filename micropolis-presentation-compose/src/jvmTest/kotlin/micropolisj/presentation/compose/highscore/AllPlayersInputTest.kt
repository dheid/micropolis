package micropolisj.presentation.compose.highscore

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/** The view of all players with keyboard, mouse and screen reader. */
@OptIn(ExperimentalTestApi::class)
class AllPlayersInputTest {
  private val players = AllPlayers()

  @BeforeEach
  fun english() {
    Locale.setDefault(Locale.US)
  }

  private fun ComposeUiTest.row(place: Int) =
    onNodeWithContentDescription("Place $place:", substring = true)

  private fun ComposeUiTest.press(key: Key) {
    onAllNodes(isFocused()).onLast().performKeyInput { pressKey(key) }
    waitForIdle()
  }

  @Test
  fun arrowKeysStepOverTheRowsLeftOut() = runComposeUiTest {
    showAllPlayers(players, withOwnRow())
    row(812).performScrollTo().requestFocus()

    press(Key.DirectionUp)
    press(Key.DirectionUp)
    press(Key.DirectionUp)

    row(3).assertIsFocused()
  }

  @Test
  fun readsWhereRowsAreLeftOut() = runComposeUiTest {
    showAllPlayers(players, withOwnRow())

    onNodeWithContentDescription("Other results in between").assertExists()
  }

  @Test
  fun tellsTheFactsOfAClickedRow() = runComposeUiTest {
    showAllPlayers(players, withOwnRow())

    row(2).performScrollTo().performClick()

    onNodeWithText("Germany · Android · Version 3.12.0").assertExists()
  }

  @Test
  fun announcesTheArrivalOfAList() = runComposeUiTest {
    showAllPlayers(players, withOwnRow())

    onNodeWithText("Top 5%, place 812 of 16,240", substring = true)
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
  }

  @Test
  fun asksAgainForAnotherSpan() = runComposeUiTest {
    showAllPlayers(players, withOwnRow())

    onNodeWithContentDescription("Time Span: This Quarter").performClick()
    onNodeWithText("This Week").performClick()
    waitForIdle()

    assertThat(players.lists.requests).hasSize(2)
  }

  @Test
  fun asksForTheCountryChosenFromThePicker() = runComposeUiTest {
    showAllPlayers(players)
    onNodeWithContentDescription("Group: Everybody").performClick()
    onNodeWithText("A Country").performClick()

    onNodeWithText("Albania").performScrollTo().performClick()
    waitForIdle()

    assertThat(players.lists.requests.last().group().pathPart()).isEqualTo("country-al")
  }

  @Test
  fun keepsTheKeyboardAfterTheButtonOfTheOptIn() = runComposeUiTest {
    players.on = false
    var closed = false
    showBothViews(players) { closed = true }
    onNodeWithText("All Players").performClick()
    onNodeWithText("Show Online Lists").requestFocus()

    press(Key.Enter)
    press(Key.Escape)

    assertThat(closed).isTrue()
  }

  @Test
  fun goesOnWithTheChoicesAfterTheButtonOfTheOptIn() = runComposeUiTest {
    players.on = false
    showAllPlayers(players)
    onNodeWithText("Show Online Lists").requestFocus()

    press(Key.Enter)

    onNodeWithContentDescription("Category: After 10 Years").assertIsFocused()
  }

  @Test
  fun returnsToMyResults() = runComposeUiTest {
    showAllPlayers(players, withOwnRow())

    onNodeWithText("My Results").performClick()

    onNodeWithContentDescription("Place 1: 500", substring = true).assertIsDisplayed()
  }
}
