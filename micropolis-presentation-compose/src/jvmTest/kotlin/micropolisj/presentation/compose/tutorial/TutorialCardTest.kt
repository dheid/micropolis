package micropolisj.presentation.compose.tutorial

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.tutorial.LessonMove
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

/** What the card of the tutorial says. */
@OptIn(ExperimentalTestApi::class)
class TutorialCardTest {
  private val lesson = LessonFixture().start()

  private fun ComposeUiTest.show(fixture: LessonFixture = lesson) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      TutorialCard(fixture.tutorial, { InterfaceTheme.LIGHT }, lessonText = { it })
    }
  }

  @Test
  fun showsNothingWithoutALesson() = runComposeUiTest {
    show(LessonFixture())

    onNodeWithTag("tutorial.card").assertDoesNotExist()
  }

  @Test
  fun saysWhichStepItIs() = runComposeUiTest {
    show()

    onNodeWithTag("tutorial.step").assert(hasText("Step 1 of 3"))
  }

  @Test
  fun showsTheTitleOfTheStep() = runComposeUiTest {
    show()

    onNodeWithTag("tutorial.step").assert(hasText("step1.title"))
  }

  @Test
  fun showsWhatToDo() = runComposeUiTest {
    show()

    onNodeWithTag("tutorial.step").assert(hasText("step1.text"))
  }

  @Test
  fun announcesAStepPolitely() = runComposeUiTest {
    show()

    onNodeWithTag("tutorial.step")
      .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
  }

  @Test
  fun confirmsACompletedStepInWords() = runComposeUiTest {
    show()

    lesson.complete(1)

    onNodeWithText("Step completed.").assertExists()
  }

  @Test
  fun confirmsNothingInAnOpenStep() = runComposeUiTest {
    show()

    onNodeWithText("Step completed.").assertDoesNotExist()
  }

  @Test
  fun saysThatTheLessonIsFinished() = runComposeUiTest {
    show()

    repeat(3) { lesson.tutorial.move(LessonMove.SKIP) }

    onNodeWithText("You have finished the tutorial. The city is yours to keep building.")
      .assertExists()
  }

  @Test
  fun saysWhyTheLessonEndedByItself() = runComposeUiTest {
    show()

    lesson.tutorial.cityReplaced()

    onNodeWithText("The tutorial has ended because another city is played now.").assertExists()
  }

  @Test
  fun leavesAfterTheLessonThatThePlayerEnded() = runComposeUiTest {
    show()

    lesson.tutorial.stop()

    onNodeWithTag("tutorial.card").assertDoesNotExist()
  }
}
