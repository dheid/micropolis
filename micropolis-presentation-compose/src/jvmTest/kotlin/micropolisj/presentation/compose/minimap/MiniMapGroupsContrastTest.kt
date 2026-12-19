package micropolisj.presentation.compose.minimap

import androidx.compose.runtime.CompositionLocalProvider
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
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.client.minimap.MiniMapModel
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.MicropolisTheme
import micropolisj.presentation.compose.contrastRatio
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val INSIDE_EDGE = 6
private const val IN_GAP = 3
// the second pixel of the ring, which the edge of one pixel does not reach
private const val IN_RING = 1

/** In high contrast the chosen group of maps is inverted, apart from the focus ring. */
@OptIn(ExperimentalTestApi::class)
class MiniMapGroupsContrastTest {
  private val model = MiniMapModel(goldenMap(Listeners()), FakeViewport())

  private fun ComposeUiTest.show() = setContent {
    CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
      MicropolisTheme(InterfaceTheme.HIGH_CONTRAST) { MiniMapGroups(model) }
    }
  }

  private fun ComposeUiTest.segment(text: String): Rect =
    onNodeWithText(text).fetchSemanticsNode().boundsInRoot

  @Test
  fun invertsTheFillOfTheChosenGroup() = runComposeUiTest {
    show()

    val pixels = onRoot().captureToImage().toPixelMap()
    val chosen = segment("Zones")
    val other = segment("Overlays")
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
    show()
    onNodeWithText("Zones").requestFocus()
    // the ring shows only once a key was pressed
    onRoot().performKeyInput { pressKey(Key.ShiftLeft) }

    val pixels = onRoot().captureToImage().toPixelMap()
    val chosen = segment("Zones")
    val left = chosen.left.toInt()
    val y = chosen.center.y.toInt()
    val ratios =
      listOf(IN_RING, INSIDE_EDGE).map {
        contrastRatio(pixels[left + IN_GAP, y], pixels[left + it, y])
      }

    assertThat(ratios).allSatisfy { assertThat(it).isGreaterThanOrEqualTo(3.0) }
  }
}
