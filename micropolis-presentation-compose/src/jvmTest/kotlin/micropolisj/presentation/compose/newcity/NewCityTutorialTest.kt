// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.compose.newcity

import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The tutorial among the choices of the "new city" dialog. */
@OptIn(ExperimentalTestApi::class)
class NewCityTutorialTest {
  private val calls = mutableListOf<String>()

  private fun ComposeUiTest.show(selected: Int) = setContent {
    NewCityContent(
      NewCityView(0, false, false, "", false, emptyList(), selected),
      TEXTS,
      NewCityHandlers(
        {},
        {},
        {},
        { calls.add("found") },
        {},
        {},
        {},
        {},
        {},
        { true },
        {},
        {},
        { calls.add("select $it") },
        onStartTutorial = { calls.add("tutorial") },
      ),
      tutorialPreview = { Text("the map of the lesson") },
    ) {
      Text("the map")
    }
  }

  private fun ComposeUiTest.row() = onNode(hasText(TEXTS.tutorialHint) and hasClickAction())

  @Test
  fun listsTheTutorial() = runComposeUiTest {
    show(NEW_MAP_ENTRY)

    row().assertExists()
  }

  @Test
  fun clickingTheTutorialSelectsIt() = runComposeUiTest {
    show(NEW_MAP_ENTRY)

    row().performClick()
    // a click waits whether a second one makes it a double click
    mainClock.advanceTimeBy(DOUBLE_CLICK_WAIT)

    assertThat(calls).containsExactly("select $TUTORIAL_ENTRY")
  }

  @Test
  fun marksTheSelectedTutorial() = runComposeUiTest {
    show(TUTORIAL_ENTRY)

    row().assertIsSelected()
  }

  @Test
  fun describesTheSelectedTutorial() = runComposeUiTest {
    show(TUTORIAL_ENTRY)

    onNodeWithText(TEXTS.tutorialDescription).assertExists()
  }

  @Test
  fun startsTheTutorialWithEnter() = runComposeUiTest {
    show(TUTORIAL_ENTRY)

    onNode(isRoot()).performKeyInput { pressKey(Key.Enter) }

    assertThat(calls).containsExactly("tutorial")
  }

  @Test
  fun namesThePrimaryButtonAfterTheTutorial() = runComposeUiTest {
    show(TUTORIAL_ENTRY)

    onNode(hasText(TEXTS.startTutorial) and hasClickAction()).performClick()

    assertThat(calls).containsExactly("tutorial")
  }

  @Test
  fun startsTheTutorialWithEnterOnItsEntry() = runComposeUiTest {
    show(NEW_MAP_ENTRY)

    row().requestFocus()
    row().performKeyInput { pressKey(Key.Enter) }

    assertThat(calls).containsExactly("tutorial")
  }
}
