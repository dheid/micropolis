package micropolisj.presentation.compose.tutorial

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.tutorial.EndReason
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** What the buttons of the tutorial card do. */
@OptIn(ExperimentalTestApi::class)
class TutorialCardButtonsTest {
  private val lesson = LessonFixture().start()
  private var closed = 0

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      TutorialCard(
        lesson.tutorial,
        { InterfaceTheme.LIGHT },
        lessonText = { it },
        onClosed = { closed++ },
      )
    }
  }

  private fun number() = lesson.tutorial.step.orElseThrow().number()

  @Test
  fun skipsAnOpenStep() = runComposeUiTest {
    show()

    onNodeWithText("Skip Step").performClick()

    assertThat(number()).isEqualTo(2)
  }

  @Test
  fun goesOnWithNextAfterACompletedStep() = runComposeUiTest {
    show()
    lesson.complete(1)

    onNodeWithText("Next").performClick()

    assertThat(number()).isEqualTo(2)
  }

  @Test
  fun offersNoSkippingOnceTheStepIsDone() = runComposeUiTest {
    show()

    lesson.complete(1)

    onNodeWithText("Skip Step").assertDoesNotExist()
  }

  @Test
  fun goesBackToTheStepBefore() = runComposeUiTest {
    show()
    onNodeWithText("Skip Step").performClick()

    onNodeWithText("Back").performClick()

    assertThat(number()).isEqualTo(1)
  }

  @Test
  fun offersNoWayBackFromTheFirstStep() = runComposeUiTest {
    show()

    onNodeWithText("Back").assertIsNotEnabled()
  }

  @Test
  fun endsTheLesson() = runComposeUiTest {
    show()

    onNodeWithText("End Tutorial").performClick()

    assertThat(lesson.tutorial.end.orElseThrow().reason()).isEqualTo(EndReason.STOPPED)
  }

  @Test
  fun givesTheFocusBackOnceTheLessonIsEnded() = runComposeUiTest {
    show()

    onNodeWithText("End Tutorial").performClick()
    waitForIdle()

    assertThat(closed).isEqualTo(1)
  }

  @Test
  fun forgetsTheEndThatThePlayerCloses() = runComposeUiTest {
    show()
    lesson.tutorial.cityReplaced()

    onNodeWithText("Close").performClick()

    assertThat(lesson.tutorial.end).isEmpty()
  }
}
