package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.LHTHR
import micropolisj.presentation.client.maplook.GraphicsSet
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val CHIMNEY = LHTHR + 2

/** The large map lights the shapes of a set with height pictures, with a GPU, when on. */
@OptIn(ExperimentalTestApi::class)
class CityMapShapedLightTest {
  private val curtain = Curtain()
  private val city = builtCity()

  /** The pixels of the map with these settings. */
  private fun pixels(
    lit: Boolean = true,
    gpu: Boolean = true,
    set: GraphicsSet = shapeSet,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      // the software renderer interprets the tile shader, so the test lets little time pass
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, FINE_TILE, StoppedTimer)
      state.graphics = set
      state.shapedLight = lit
      city.cityMap.setTile(1, 0, DIRT)
      city.cityMap.setTile(0, 0, CHIMNEY)
      setContent {
        SmallMap(state, gpu, curtain = curtain)
      }
      curtain.pass(mainClock, 100)
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  @Test
  fun `draws the light and the shadows only when they are switched on`() {
    assertThat(pixels()).isNotEqualTo(pixels(lit = false))
  }

  @Test
  fun `leaves the map as it is without a GPU`() {
    assertThat(pixels(gpu = false)).isEqualTo(pixels(lit = false, gpu = false))
  }

  @Test
  fun `leaves the classic pictures as they are`() {
    val classic = GraphicsSet.classic()
    assertThat(pixels(set = classic)).isEqualTo(pixels(lit = false, set = classic))
  }
}
