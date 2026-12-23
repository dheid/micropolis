package micropolisj.presentation.compose.tutorial

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import org.junit.jupiter.api.Test

private const val HIGH = 600
private const val LOW = 212

/**
 * A notice that opens or closes makes the card of the tutorial low or high, which moves the way to
 * end the lesson between the row of the buttons and the number of the step.
 */
@OptIn(ExperimentalTestApi::class)
class TutorialCardResizeTest {
  private val lesson = LessonFixture().start()
  private var height by mutableStateOf(HIGH)

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Box(Modifier.requiredSize(360.dp, height.dp)) {
        TutorialCard(lesson.tutorial, { InterfaceTheme.LIGHT }, lessonText = { it })
      }
    }
  }

  private fun ComposeUiTest.focusEndAndResize(from: Int, to: Int) {
    height = from
    show()
    onNodeWithText("End Tutorial").performSemanticsAction(SemanticsActions.RequestFocus)
    height = to
    waitForIdle()
  }

  @Test
  fun keepsTheFocusOnTheWayToEndWhenTheCardBecomesLow() = runComposeUiTest {
    focusEndAndResize(HIGH, LOW)

    onNodeWithText("End Tutorial").assertIsFocused()
  }

  @Test
  fun keepsTheFocusOnTheWayToEndWhenTheCardBecomesHighAgain() = runComposeUiTest {
    focusEndAndResize(LOW, HIGH)

    onNodeWithText("End Tutorial").assertIsFocused()
  }
}
