package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.client.layout.FoldingPart
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val NAME = "Side Panel"
private const val PART = "part"
private const val DRAG_STEPS = 10
private const val DRAG_STEP = 80f

@OptIn(ExperimentalTestApi::class)
class FoldingSplitTest {
  @Composable
  private fun Split(part: FoldingPart) {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Box(Modifier.size(600.dp, 400.dp)) {
        FoldingSplit(part, PartSide.RIGHT, 200.dp, NAME, 10.dp, { Text(PART) }) { Text("main") }
      }
    }
  }

  @Test
  fun showsAnUnfoldedPart() = runComposeUiTest {
    setContent { Split(FoldingPart.resizable()) }

    onNodeWithText(PART).assertExists()
  }

  @Test
  fun theArrowFoldsThePartAway() = runComposeUiTest {
    setContent { Split(FoldingPart.resizable()) }

    onNodeWithContentDescription(NAME).performClick()

    onNodeWithText(PART).assertDoesNotExist()
  }

  @Test
  fun theArrowBringsAFoldedPartBack() = runComposeUiTest {
    setContent { Split(FoldingPart.foldedAtFirst()) }

    onNodeWithContentDescription(NAME).performClick()

    onNodeWithText(PART).assertExists()
  }

  @Test
  fun followsAPartThatSomethingElseFolded() = runComposeUiTest {
    val part = FoldingPart.resizable()
    setContent { Split(part) }
    waitForIdle()

    runOnUiThread { part.toggle() }

    onNodeWithText(PART).assertDoesNotExist()
  }

  @Test
  fun draggingTheDividerTowardsThePartFoldsIt() = runComposeUiTest {
    val part = FoldingPart.resizable()
    setContent { Split(part) }

    onNodeWithContentDescription(NAME).performMouseInput {
      moveTo(center)
      press()
      repeat(DRAG_STEPS) { moveBy(Offset(DRAG_STEP, 0f)) }
      release()
    }

    assertThat(part.isFolded).isTrue()
  }
}
