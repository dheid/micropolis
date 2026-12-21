package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.map.CityLocation
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val POINTER = 100
private const val FRAME = 16L
private const val GLIDE = 180L
private const val SIDE = 240

/** In the modern mode the view glides to the zoom the player chose instead of jumping. */
@OptIn(ExperimentalTestApi::class)
class ViewGlideOnMapTest {
  private val state = CityMapState(builtCity().mapSource, TILE, StoppedTimer)

  private fun ComposeUiTest.showMap(gpu: Boolean = true) {
    mainClock.autoAdvance = false
    setContent {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ENGLISH,
        LocalGpuRendering provides gpu,
      ) {
        // small, because every frame runs the map shader for each pixel in the software renderer
        Box(Modifier.size(SIDE.dp)) { CityMap(state) }
      }
    }
    mainClock.advanceTimeBy(100)
    runOnIdle { state.view.scrollTo(160, 160) }
  }

  private fun ComposeUiTest.zoomIn() {
    runOnIdle { state.glide.zoomTo(32, POINTER, POINTER) }
  }

  private fun tileUnderPointer(): CityLocation = state.view.tileAt(POINTER, POINTER)

  @Test
  fun `still shows the old zoom in the first frame of the glide`() = runComposeUiTest {
    state.glidingView = true
    showMap()
    zoomIn()
    mainClock.advanceTimeBy(FRAME)

    assertThat(state.view.tileSize).isEqualTo(16)
  }

  @Test
  fun `shows a size in between in the middle of the glide`() = runComposeUiTest {
    state.glidingView = true
    showMap()
    zoomIn()
    mainClock.advanceTimeBy(FRAME)
    mainClock.advanceTimeBy(GLIDE / 2)

    assertThat(state.view.tileSize).isBetween(17, 31)
  }

  @Test
  fun `shows the new zoom after the glide`() = runComposeUiTest {
    state.glidingView = true
    showMap()
    zoomIn()
    mainClock.advanceTimeBy(FRAME)
    mainClock.advanceTimeBy(2 * GLIDE)

    assertThat(state.view.tileSize).isEqualTo(32)
  }

  @Test
  fun `keeps the tile under the pointer at every frame`() = runComposeUiTest {
    state.glidingView = true
    showMap()
    val before = tileUnderPointer()
    zoomIn()
    mainClock.advanceTimeBy(FRAME)
    val first = tileUnderPointer()
    mainClock.advanceTimeBy(48)
    val second = tileUnderPointer()
    mainClock.advanceTimeBy(48)
    val third = tileUnderPointer()
    mainClock.advanceTimeBy(2 * GLIDE)
    val last = tileUnderPointer()

    assertThat(listOf(first, second, third, last)).containsOnly(before)
  }

  @Test
  fun `asks for no further frame after the glide`() = runComposeUiTest {
    state.glidingView = true
    showMap()
    zoomIn()
    mainClock.advanceTimeBy(FRAME)
    mainClock.advanceTimeBy(2 * GLIDE)

    assertThat(state.glide.isMoving).isFalse()
  }

  @Test
  fun `zooms at once when the switch is off`() = runComposeUiTest {
    showMap()
    zoomIn()

    assertThat(state.view.tileSize).isEqualTo(32)
  }

  @Test
  fun `zooms at once with reduced motion`() = runComposeUiTest {
    state.glidingView = true
    state.setReducedMotion(true)
    showMap()
    zoomIn()

    assertThat(state.view.tileSize).isEqualTo(32)
  }

  @Test
  fun `zooms at once without a GPU`() = runComposeUiTest {
    state.glidingView = true
    showMap(gpu = false)
    zoomIn()

    assertThat(state.view.tileSize).isEqualTo(32)
  }
}
