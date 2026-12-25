// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.compose.newcity

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import java.util.function.Supplier
import micropolisj.foundation.view.MapSource
import micropolisj.gameplay.City
import micropolisj.gameplay.setting.GameMode
import micropolisj.presentation.client.newcity.GeneratedMaps
import micropolisj.presentation.client.newcity.NewCityActions
import micropolisj.presentation.client.newcity.NewCityChooser
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The choice with which the "new city" dialog opens. */
@OptIn(ExperimentalTestApi::class)
class NewCitySuggestionTest {
  private val started = mutableListOf<String>()

  private fun city() = City(java.util.Random(1))

  private fun lesson(key: String, map: Supplier<MapSource>) =
    NewCityLesson(key, false, map) { started.add(key) }

  private fun ComposeUiTest.open(
    suggested: Boolean,
    selected: Int = 0,
    note: String = "",
    map: Supplier<MapSource> = Supplier { city().mapSource },
  ) {
    val chooser =
      NewCityChooser(
        GeneratedMaps({ city() }, { GameMode.MODERN }, { _, _ -> }, { 1L }),
        0,
        false,
      ) {}
    val done = CompletableFuture.completedFuture(true)
    val parts =
      NewCityParts(
        chooser,
        false,
        NewCityActions({}, {}, {}, { done }, {}),
        NewCityTutorial(
          suggested,
          listOf(lesson("tutorial.getting_started", map), lesson("tutorial.money", map)),
          selected,
        ),
        emptyList(),
        { done },
        { false },
        weeklyOffer(),
        challengeOffer(),
      ) {
        0
      }
    setContent { NewCityScreen(parts) { note } }
  }

  private fun ComposeUiTest.press(label: String) =
    onNode(hasText(label) and hasClickAction()).performClick()

  @Test
  fun choosesTheSuggestedTutorial() = runComposeUiTest {
    open(suggested = true)

    press("Start Tutorial")

    assertThat(started).containsExactly("tutorial.getting_started")
  }

  @Test
  fun startsTheLessonThatIsSelectedAtFirst() = runComposeUiTest {
    open(suggested = true, selected = 1)

    press("Start Tutorial")

    assertThat(started).containsExactly("tutorial.money")
  }

  @Test
  fun startsTheLessonThePlayerChoosesByItsName() = runComposeUiTest {
    open(suggested = true)

    press("Money")
    mainClock.advanceTimeBy(DOUBLE_CLICK_WAIT)
    press("Start Tutorial")

    assertThat(started).containsExactly("tutorial.money")
  }

  @Test
  fun readsTheLessonMapsOffTheUiThread() = runComposeUiTest {
    val reader = CompletableFuture<Thread>()
    open(suggested = true) {
      reader.complete(Thread.currentThread())
      city().mapSource
    }
    waitForIdle()

    assertThat(reader.get(5, TimeUnit.SECONDS)).isNotEqualTo(runOnIdle { Thread.currentThread() })
  }

  @Test
  fun saysWhatTheLostScenarioReached() = runComposeUiTest {
    open(suggested = false, note = "Scenario: Tokyo: You finished with 350 points.")

    onNode(hasText("Scenario: Tokyo: You finished with 350 points.")).assertExists()
  }

  @Test
  fun choosesTheNewMapWithoutASuggestion() = runComposeUiTest {
    open(suggested = false)

    onNode(hasText("Start Tutorial") and hasClickAction()).assertDoesNotExist()
  }
}
