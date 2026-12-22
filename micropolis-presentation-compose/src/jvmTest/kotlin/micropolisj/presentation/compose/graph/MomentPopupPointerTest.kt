package micropolisj.presentation.compose.graph

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import java.util.Locale
import micropolisj.foundation.setting.InterfaceTheme
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val WIDTH = 1024
private const val HEIGHT = 600

/** The popup of the moments under a finger or a pointer, and where it goes. */
class MomentPopupPointerTest {
  /**
   * Whether something lies above the pane at the foot of a window after the [taps], as only the
   * open popup does.
   */
  private fun popupShownAfter(taps: List<Offset>): Boolean {
    val scene =
      ImageComposeScene(width = WIDTH, height = HEIGHT, density = Density(1f)) {
        CompositionLocalProvider(LocalGuiLocale provides Locale.ENGLISH) {
          FootPane(InterfaceTheme.LIGHT, twoMoments())
        }
      }
    var time = 0L
    fun draw() = repeat(4) { scene.render(time++ * 100_000_000L) }
    draw()
    for (tap in taps) {
      scene.sendPointerEvent(PointerEventType.Press, tap, type = PointerType.Touch)
      scene.sendPointerEvent(PointerEventType.Release, tap, type = PointerType.Touch)
      draw()
    }
    val pixels = scene.render(time * 100_000_000L).toComposeImageBitmap().toPixelMap()
    scene.close()
    return pixels[PROBE.x.toInt(), PROBE.y.toInt()].alpha > 0f
  }

  @Test
  fun opensByATap() {
    assertThat(popupShownAfter(listOf(BUTTON_PLACE))).isTrue()
  }

  @Test
  fun closesByATapOutside() {
    assertThat(popupShownAfter(listOf(BUTTON_PLACE, OUTSIDE))).isFalse()
  }

  @Test
  fun opensAboveAButtonNearTheFootOfTheWindow() {
    val place = popupPlace(IntRect(200, 450, 300, 480), IntSize(WIDTH, HEIGHT), IntSize(360, 240))

    assertThat(place).isEqualTo(IntOffset(200, 210))
  }

  @Test
  fun staysWithinANarrowWindow() {
    val place = popupPlace(IntRect(300, 450, 400, 480), IntSize(400, 600), IntSize(360, 240))

    assertThat(place).isEqualTo(IntOffset(40, 210))
  }

  private companion object {
    // the button stands right of the range
    val BUTTON_PLACE = Offset(300f, HEIGHT - GRAPHS_HEIGHT + 24f)
    val PROBE = Offset(350f, HEIGHT - GRAPHS_HEIGHT - 60f)
    val OUTSIDE = Offset(900f, 20f)
  }
}
