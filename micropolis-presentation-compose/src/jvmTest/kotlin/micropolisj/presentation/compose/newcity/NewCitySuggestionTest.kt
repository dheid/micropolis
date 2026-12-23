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
import kotlin.random.asJavaRandom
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
  private var started = 0

  private fun city() = City(kotlin.random.Random(1).asJavaRandom())

  private fun ComposeUiTest.open(suggested: Boolean) {
    val chooser = NewCityChooser(GeneratedMaps({ city() }, { GameMode.MODERN }, {}), 0, false) {}
    val done = CompletableFuture.completedFuture(true)
    val parts =
      NewCityParts(
        chooser,
        false,
        NewCityActions({}, {}, {}, { done }, {}),
        NewCityTutorial(suggested, city().mapSource) { started++ },
        emptyList(),
        { done },
        { false },
      ) {
        0
      }
    setContent { NewCityScreen(parts) }
  }

  private fun ComposeUiTest.press(label: String) =
    onNode(hasText(label) and hasClickAction()).performClick()

  @Test
  fun choosesTheSuggestedTutorial() = runComposeUiTest {
    open(suggested = true)

    press("Start Tutorial")

    assertThat(started).isEqualTo(1)
  }

  @Test
  fun choosesTheNewMapWithoutASuggestion() = runComposeUiTest {
    open(suggested = false)

    onNode(hasText("Start Tutorial") and hasClickAction()).assertDoesNotExist()
  }
}
