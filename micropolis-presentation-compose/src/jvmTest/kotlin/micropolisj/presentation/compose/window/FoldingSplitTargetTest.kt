package micropolisj.presentation.compose.window

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.presentation.client.layout.FoldingPart
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val NAME = "Side Panel"

@OptIn(ExperimentalTestApi::class)
class FoldingSplitTargetTest {
  private val part = FoldingPart.resizable()

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      Box(Modifier.size(600.dp, 400.dp)) {
        FoldingSplit(part, PartSide.RIGHT, 200.dp, NAME, 10.dp, { Text("part") }) { Text("main") }
      }
    }
  }

  private fun ComposeUiTest.clickAt(x: Float) {
    onNodeWithContentDescription(NAME).performMouseInput { click(Offset(x, centerY)) }
    waitForIdle()
  }

  @Test
  fun theArrowIsATargetOfTheMinimumSize() = runComposeUiTest {
    show()

    onNodeWithContentDescription(NAME).assertWidthIsAtLeast(24.dp).assertHeightIsAtLeast(24.dp)
  }

  @Test
  fun theTargetReachesBeyondTheDividerIntoThePart() = runComposeUiTest {
    show()

    onNodeWithContentDescription(NAME).performMouseInput { click(Offset(width - 1f, centerY)) }

    assertThat(part.isFolded).isTrue()
  }

  @Test
  fun theTargetOfAFoldedPartReachesIntoTheMainContent() = runComposeUiTest {
    part.toggle()
    show()

    clickAt(1f)

    assertThat(part.isFolded).isFalse()
  }
}
