package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.contrastRatio
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The chosen range is filled, clear of its focus ring. */
@OptIn(ExperimentalTestApi::class)
class GraphSelectionIndicatorTest {
  private val theme = mutableStateOf(InterfaceTheme.LIGHT)

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      GraphScreen(seededBoard(), theme.value)
    }
  }

  private fun ComposeUiTest.range(text: String): Rect =
    onNodeWithText(text).fetchSemanticsNode().boundsInRoot

  private fun ComposeUiTest.pixels(): PixelMap = onRoot().captureToImage().toPixelMap()

  private fun PixelMap.fill(chip: Rect) = this[chip.left.toInt() + 3, chip.center.y.toInt()]

  @Test
  fun fillsTheChosenRangeInEveryTheme() = runComposeUiTest {
    show()

    val ratios =
      InterfaceTheme.entries.map {
        theme.value = it
        waitForIdle()
        val pixels = pixels()
        contrastRatio(pixels.fill(range("10 Years")), pixels.fill(range("120 Years")))
      }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3.0) }
  }

  @Test
  fun keepsAGapBetweenTheFocusRingAndTheFill() = runComposeUiTest {
    show()
    onNodeWithText("10 Years").requestFocus()

    val chip = range("10 Years")
    val y = chip.center.y.toInt()
    val pixels = pixels()
    val (ring, gap, fill) = listOf(-3, -1, 3).map { pixels[chip.left.toInt() + it, y] }

    assertThat(listOf(contrastRatio(ring, gap), contrastRatio(gap, fill))).allSatisfy {
      assertThat(it).isGreaterThanOrEqualTo(3.0)
    }
  }
}
