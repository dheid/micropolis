package micropolisj.presentation.compose.newcity

import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

internal val TEXTS =
  NewCityTexts(
    newCity = "Found a New City",
    preview = "Map Preview",
    previous = "Previous Map",
    next = "Next Map",
    difficulty = "Difficulty",
    levels = listOf("Easy", "Medium", "Hard"),
    play = "Found City on This Map",
    openCity = "Open a City",
    load = "Load City",
    samples = "Sample Cities",
    scenarios = "Scenarios",
    manual = "Manual",
    manualOpensBrowser = "Manual (Opens in Browser)",
    noBrowser = "No browser could be started.",
    settings = "Settings",
    cancel = "Cancel",
    continuePlaying = "Continue Playing",
    continueCity = { "Continue “$it”" },
    newMap = "New Map",
    newMapHint = "Found a city on fresh land",
    mapNumber = { "Map $it" },
    firstMap = "This Is the First Map",
    generatingMap = "Generating the Next Map…",
    water = "Water",
    forest = "Forest",
    land = "Land",
    percent = { "$it%" },
    loadHint = "A city you saved",
    samplesHint = "Cities to explore",
    scenariosHint = "Cities with a goal",
    tutorial = "Tutorial",
    tutorialHint = "Learn the game step by step",
    tutorialNote = "About ten minutes each",
    lessonFinished = "Finished",
    startTutorial = "Start Tutorial",
    weekly = "Map of the Week",
    weeklyHint = "The same map for everybody",
    weeklyBack = "Back to New Maps",
    weeklyBackHint = "Your map is kept",
    challenge = "Enter a Challenge Code…",
    challengeHint = "Play a Friend’s Map and Beat It",
    challengeCaption = "A Friend’s Challenge",
    challengeFixed = "A Challenge Is Played on Its Own Map",
    weeklyFixed = "The same for everybody",
  )

@OptIn(ExperimentalTestApi::class)
class NewCityContentTest {
  private val calls = mutableListOf<String>()
  private var browserStarts = true

  private fun handlers() =
    NewCityHandlers(
      onPrevious = { calls.add("previous") },
      onNext = { calls.add("next") },
      onSelectLevel = { calls.add("level $it") },
      onFound = { calls.add("found") },
      onContinue = { calls.add("continue") },
      onLoad = { calls.add("load") },
      onSamples = { calls.add("samples") },
      onScenarios = { calls.add("scenarios") },
      onSettings = { calls.add("settings") },
      onOpenManual = { calls.add("manual").let { browserStarts } },
      onCancel = { calls.add("cancel") },
      onDismiss = { calls.add("dismiss") },
      onSelectRecent = { calls.add("select $it") },
    )

  private fun view(
    level: Int = 0,
    canGoPrevious: Boolean = false,
    busy: Boolean = false,
    showCancel: Boolean = false,
  ) =
    NewCityView(
      level,
      canGoPrevious,
      busy,
      "https://example.org/manual",
      showCancel,
      emptyList(),
      0,
    )

  private fun ComposeUiTest.show(view: NewCityView) = setContent {
    NewCityContent(view, TEXTS, handlers()) { Text("the map") }
  }

  @Test
  fun showsThePreviewWithAName() = runComposeUiTest {
    show(view())

    onNodeWithContentDescription("Map Preview").assertIsDisplayed()
  }

  @Test
  fun thereIsNoMapBeforeTheFirstOne() = runComposeUiTest {
    show(view(canGoPrevious = false))

    onNodeWithContentDescription("Previous Map").assertIsNotEnabled()
  }

  @Test
  fun goesBackToAnEarlierMap() = runComposeUiTest {
    show(view(canGoPrevious = true))

    onNodeWithContentDescription("Previous Map").performClick()

    assertThat(calls).containsExactly("previous")
  }

  @Test
  fun asksForTheNextMap() = runComposeUiTest {
    show(view())

    onNodeWithContentDescription("Next Map").performClick()

    assertThat(calls).containsExactly("next")
  }

  @Test
  fun doesNotAskForAnotherMapWhileOneIsGenerated() = runComposeUiTest {
    show(view(busy = true))

    onNodeWithContentDescription("Next Map").assertIsNotEnabled()
  }

  @Test
  fun marksTheSelectedDifficulty() = runComposeUiTest {
    show(view(level = 1))

    onNodeWithText("Medium").assertIsSelected()
  }

  @Test
  fun choosesADifficulty() = runComposeUiTest {
    show(view())

    onNodeWithText("Hard").performClick()

    assertThat(calls).containsExactly("level 2")
  }

  @Test
  fun foundsTheCity() = runComposeUiTest {
    show(view())

    onNodeWithText("Found City on This Map").performClick()

    assertThat(calls).containsExactly("found")
  }

  @Test
  fun enterFoundsTheCityWithoutALastCity() = runComposeUiTest {
    show(view())

    onNodeWithText("Found City on This Map").performKeyInput { pressKey(Key.Enter) }

    assertThat(calls).containsExactly("found")
  }

  @Test
  fun escapeDismisses() = runComposeUiTest {
    show(view())

    onNodeWithText("Found City on This Map").performKeyInput { pressKey(Key.Escape) }

    assertThat(calls).containsExactly("dismiss")
  }

  @Test
  fun loadsACity() = runComposeUiTest {
    show(view())

    onNodeWithText("Load City").performClick()

    assertThat(calls).containsExactly("load")
  }

  @Test
  fun opensTheSettings() = runComposeUiTest {
    show(view())

    onNodeWithText("Settings").performClick()

    assertThat(calls).containsExactly("settings")
  }

  @Test
  fun cancelsOnlyWhenOffered() = runComposeUiTest {
    show(view(showCancel = false))

    onAllNodesWithText("Cancel").assertCountEquals(0)
  }

  @Test
  fun showsTheAddressWhenNoBrowserStarts() = runComposeUiTest {
    browserStarts = false
    show(view())

    onNodeWithContentDescription("Manual (Opens in Browser)").performClick()

    onNodeWithText("No browser could be started.\nhttps://example.org/manual").assertIsDisplayed()
  }
}
