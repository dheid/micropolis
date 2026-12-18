package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.client.layout.FoldingPart
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.showsFocusRing
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val NAME = "Graphs"
private const val PREFERRED = 200
private const val AVAILABLE = 590

@OptIn(ExperimentalTestApi::class)
class FoldingSplitKeyboardTest {
  private val part = FoldingPart.resizable()

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Box(Modifier.size(600.dp, 400.dp)) {
        FoldingSplit(part, PartSide.RIGHT, PREFERRED.dp, NAME, 10.dp, { Text("part") }) {
          Text("main")
        }
      }
    }
  }

  private fun ComposeUiTest.press(key: Key) {
    onNodeWithContentDescription(NAME).requestFocus()
    onNodeWithContentDescription(NAME).performKeyInput { pressKey(key) }
  }

  @Test
  fun theArrowKeyTowardsTheMainContentGrowsThePart() = runComposeUiTest {
    show()

    press(Key.DirectionLeft)
    waitForIdle()

    assertThat(part.shownLength(PREFERRED, AVAILABLE)).isGreaterThan(PREFERRED)
  }

  @Test
  fun theArrowKeyTowardsThePartShrinksIt() = runComposeUiTest {
    show()

    press(Key.DirectionRight)
    waitForIdle()

    assertThat(part.shownLength(PREFERRED, AVAILABLE)).isLessThan(PREFERRED)
  }

  @Test
  fun ringsTheFocusedArrow() = runComposeUiTest {
    show()

    assertThat(onNodeWithContentDescription(NAME).showsFocusRing()).isTrue()
  }
}
