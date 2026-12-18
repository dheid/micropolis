package micropolisj.presentation.compose.status

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.contrastRatio
import micropolisj.presentation.compose.micropolisColorScheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private val TEXTS =
  StatusTexts(
    "",
    "Date:",
    "Jan 1900",
    "Funds:",
    "$1",
    "Funds $1",
    "+$1",
    "+$1",
    "P:",
    "1",
    "B",
    "S",
    StatusSlots(emptyList(), emptyList(), emptyList(), emptyList()),
  )

/** The chosen speed is a filled block with a bar under it, so that it also shows in grayscale. */
@OptIn(ExperimentalTestApi::class)
class SpeedIndicatorTest {
  private val theme = mutableStateOf(InterfaceTheme.LIGHT)

  private fun ComposeUiTest.show() = setContent {
    MicropolisTheme(theme.value) {
      StatusBarContent(
        TEXTS,
        listOf(SpeedChoice("Slow", 1, false) {}, SpeedChoice("Normal", 2, true) {}),
        ImageBitmap(1, 1),
      ) {}
    }
  }

  private fun ComposeUiTest.bounds(speed: String): Rect =
    onNodeWithContentDescription(speed).fetchSemanticsNode().boundsInRoot

  private fun ComposeUiTest.pixels(): PixelMap =
    onAllNodes(SemanticsMatcher("root") { it.isRoot })[0].captureToImage().toPixelMap()

  // left of the chevrons, inside the fill
  private fun PixelMap.fill(button: Rect) = this[button.left.toInt() + 5, button.center.y.toInt()]

  private fun PixelMap.below(button: Rect) =
    this[button.center.x.toInt(), button.bottom.toInt() + 2]

  @Test
  fun fillsTheChosenSpeedInEveryTheme() = runComposeUiTest {
    show()

    val ratios =
      InterfaceTheme.entries.map {
        theme.value = it
        waitForIdle()
        val pixels = pixels()
        contrastRatio(pixels.fill(bounds("Normal")), pixels.fill(bounds("Slow")))
      }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3.0) }
  }

  @Test
  fun drawsTheChevronsOfTheChosenSpeedSoThatTheyShow() = runComposeUiTest {
    show()

    val button = bounds("Normal")
    val pixels = pixels()
    val ratios =
      (button.left.toInt() + 8 until button.right.toInt() - 8).map {
        contrastRatio(pixels[it, button.center.y.toInt() - 3], pixels.fill(button))
      }

    assertThat(ratios.max()).isGreaterThanOrEqualTo(3.0)
  }

  @Test
  fun drawsABarUnderTheChosenSpeed() = runComposeUiTest {
    show()

    assertThat(pixels().below(bounds("Normal")))
      .isEqualTo(micropolisColorScheme(InterfaceTheme.LIGHT).onSurface)
  }

  @Test
  fun drawsNoBarUnderTheOtherSpeeds() = runComposeUiTest {
    show()

    assertThat(pixels().below(bounds("Slow")))
      .isEqualTo(micropolisColorScheme(InterfaceTheme.LIGHT).surface)
  }

  @Test
  fun keepsAGapBetweenTheFocusRingAndTheFill() = runComposeUiTest {
    show()
    onNodeWithContentDescription("Normal").requestFocus()
    // the ring shows for keyboard focus only
    onNodeWithContentDescription("Normal").performKeyInput { pressKey(Key.ShiftLeft) }

    val button = bounds("Normal")
    val y = button.center.y.toInt()
    val pixels = pixels()
    val (ring, gap, fill) = listOf(0, 2, 4).map { pixels[button.left.toInt() + it, y] }

    assertThat(listOf(contrastRatio(ring, gap), contrastRatio(gap, fill))).allSatisfy {
      assertThat(it).isGreaterThanOrEqualTo(3.0)
    }
  }
}
