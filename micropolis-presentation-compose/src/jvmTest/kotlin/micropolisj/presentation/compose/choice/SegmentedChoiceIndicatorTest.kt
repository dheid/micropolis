package micropolisj.presentation.compose.choice

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.contrastRatio
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val INSIDE_EDGE = 6
private const val IN_GAP = 3
// the second pixel of the ring, which the edge of one pixel does not reach
private const val IN_RING = 1

/** The chosen segment stands out by its outline in every theme, not by color alone. */
@OptIn(ExperimentalTestApi::class)
class SegmentedChoiceIndicatorTest {
  private val theme = mutableStateOf(InterfaceTheme.LIGHT)

  private fun ComposeUiTest.show() = setContent {
    MicropolisTheme(theme.value) {
      SegmentedChoice(listOf("Ten", "Many"), "Ten", { it }, label = "Range") {}
    }
  }

  private fun ComposeUiTest.segment(text: String): Rect =
    onNodeWithText(text).fetchSemanticsNode().boundsInRoot

  @Test
  fun outlinesTheChosenSegmentInEveryTheme() = runComposeUiTest {
    show()

    val ratios =
      InterfaceTheme.entries.map {
        theme.value = it
        waitForIdle()
        val pixels = onRoot().captureToImage().toPixelMap()
        val chosen = segment("Ten")
        val other = segment("Many")
        val y = chosen.center.y.toInt()
        contrastRatio(pixels[chosen.left.toInt(), y], pixels[other.left.toInt(), y])
      }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3.0) }
  }

  @Test
  fun invertsTheFillOfTheChosenSegmentInHighContrast() = runComposeUiTest {
    theme.value = InterfaceTheme.HIGH_CONTRAST
    show()

    val pixels = onRoot().captureToImage().toPixelMap()
    val chosen = segment("Ten")
    val other = segment("Many")
    val y = chosen.center.y.toInt()
    val ratio =
      contrastRatio(
        pixels[chosen.left.toInt() + INSIDE_EDGE, y],
        pixels[other.left.toInt() + INSIDE_EDGE, y],
      )

    assertThat(ratio).isGreaterThanOrEqualTo(3.0)
  }

  @Test
  fun keepsTheFocusRingApartFromTheInvertedFill() = runComposeUiTest {
    theme.value = InterfaceTheme.HIGH_CONTRAST
    show()
    onNodeWithText("Ten").requestFocus()
    // the ring shows only once a key was pressed
    onRoot().performKeyInput { pressKey(Key.ShiftLeft) }

    val pixels = onRoot().captureToImage().toPixelMap()
    val chosen = segment("Ten")
    val left = chosen.left.toInt()
    val y = chosen.center.y.toInt()
    val ratios =
      listOf(IN_RING, INSIDE_EDGE).map {
        contrastRatio(pixels[left + IN_GAP, y], pixels[left + it, y])
      }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3.0) }
  }
}
