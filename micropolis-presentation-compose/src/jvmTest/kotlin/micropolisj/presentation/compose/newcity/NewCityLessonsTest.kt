// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.compose.newcity

import androidx.compose.material3.Text
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val LESSONS =
  listOf(
    LessonRow("First Steps", "The first town", true),
    LessonRow("Money", "Taxes and a loan", false),
    LessonRow("Safety", "Police and fire", false),
  )

/** The lessons the "new city" dialog lists under the tutorial. */
@OptIn(ExperimentalTestApi::class)
class NewCityLessonsTest {
  private val calls = mutableListOf<String>()

  private fun ComposeUiTest.show(selected: Int = 1) = setContent {
    NewCityContent(
      NewCityView(
        0,
        false,
        false,
        "",
        false,
        emptyList(),
        TUTORIAL_ENTRY,
        lessons = LESSONS,
        selectedLesson = selected,
      ),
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
        {},
        onStartTutorial = { calls.add("start") },
        onSelectLesson = { calls.add("select $it") },
      ),
      lessonThumbnail = { Text("map $it") },
    ) {
      Text("the map")
    }
  }

  private fun ComposeUiTest.row(number: Int) =
    onNode(hasText(LESSONS[number].title) and hasClickAction())

  @Test
  fun listsEachLessonWithWhatItTeaches() = runComposeUiTest {
    show()

    onNode(hasText("Safety") and hasText("Police and fire") and hasClickAction()).assertExists()
  }

  @Test
  fun marksAFinishedLessonWithASignAndAWord() = runComposeUiTest {
    show()

    onNode(hasText("First Steps") and hasText("✓ Finished") and hasClickAction()).assertExists()
  }

  @Test
  fun marksNoOtherLessonAsFinished() = runComposeUiTest {
    show()

    onAllNodesWithText("✓ Finished").assertCountEquals(1)
  }

  @Test
  fun marksTheSelectedLesson() = runComposeUiTest {
    show(selected = 2)

    row(2).assertIsSelected()
  }

  @Test
  fun selectsAClickedLesson() = runComposeUiTest {
    show()

    row(2).performClick()
    mainClock.advanceTimeBy(DOUBLE_CLICK_WAIT)

    assertThat(calls).containsExactly("select 2")
  }

  @Test
  fun movesTheSelectionWithTheArrowKeys() = runComposeUiTest {
    show()

    row(1).requestFocus()
    row(1).performKeyInput { pressKey(Key.DirectionDown) }

    assertThat(calls).containsExactly("select 2")
  }

  @Test
  fun startsTheLessonWithEnterOnItsRow() = runComposeUiTest {
    show()

    row(1).requestFocus()
    row(1).performKeyInput { pressKey(Key.Enter) }

    assertThat(calls).containsExactly("start")
  }

  @Test
  fun showsTheMapOfEachLesson() = runComposeUiTest {
    show()

    onNode(hasText("map 2") and hasClickAction()).assertExists()
  }
}
