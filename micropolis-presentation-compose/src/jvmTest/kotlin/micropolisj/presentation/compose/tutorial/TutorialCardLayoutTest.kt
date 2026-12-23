package micropolisj.presentation.compose.tutorial

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val LONG_TEXT = "Draw a road beside the zone. ".repeat(40)

/** Where the parts of the tutorial card lie. */
@OptIn(ExperimentalTestApi::class)
class TutorialCardLayoutTest {
  private val lesson = LessonFixture().start()

  private fun ComposeUiTest.show(
    height: Int = 600,
    text: String = "Build a road.",
  ) = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Box(Modifier.size(420.dp, height.dp)) {
        TutorialCard(lesson.tutorial, { InterfaceTheme.LIGHT }, lessonText = { text })
      }
    }
  }

  private fun ComposeUiTest.bounds(text: String) = onNodeWithText(text).getUnclippedBoundsInRoot()

  // a button beside the number of the step would cost the text a row of its own where labels are
  // long
  @Test
  fun setsTheWayToEndInTheRowOfTheOtherButtons() = runComposeUiTest {
    show()

    val end = bounds("End Tutorial")

    assertThat(end.top < bounds("Back").bottom && end.bottom > bounds("Back").top).isTrue()
  }

  // the card above which a notice stands at a large interface size: no room is spent on a
  // confirmation that is not there yet, nor on a second gap between the wrapped buttons
  @Test
  fun keepsTheWholeTitleInSightInALowNarrowCard() = runComposeUiTest {
    setContent {
      CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
        Box(Modifier.size(337.dp, 212.dp)) {
          TutorialCard(
            lesson.tutorial,
            { InterfaceTheme.LIGHT },
            lessonText = { if (it.endsWith(".title")) "Roads" else LONG_TEXT },
          )
        }
      }
    }
    val title = onNodeWithText("Roads", useUnmergedTree = true)

    assertThat(title.getBoundsInRoot().bottom).isEqualTo(title.getUnclippedBoundsInRoot().bottom)
  }

  // the card has 16 dp beside its text, and the scrollbar of a long text needs 8 dp more
  @Test
  fun keepsTheTextClearOfItsScrollbar() = runComposeUiTest {
    show(height = 300, text = LONG_TEXT)

    val text = onNodeWithTag("tutorial.text", useUnmergedTree = true).getUnclippedBoundsInRoot()
    val card = onNodeWithTag("tutorial.card").getUnclippedBoundsInRoot()

    assertThat(card.right - text.right).isGreaterThanOrEqualTo(24.dp)
  }

  @Test
  fun setsTheWayOnRightOfTheWayBack() = runComposeUiTest {
    show()

    val forward = bounds("Skip Step")

    assertThat(forward.left >= bounds("Back").right).isTrue()
  }

  @Test
  fun keepsTheConfirmationInSightUnderALongText() = runComposeUiTest {
    show(height = 300, text = LONG_TEXT)

    lesson.complete(1)

    onNodeWithText("Step completed.").assertIsDisplayed()
  }
}
