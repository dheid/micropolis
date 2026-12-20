package micropolisj.presentation.compose.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import java.util.Locale
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.NUCLEAR
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.presentation.client.maplook.NightTint
import micropolisj.presentation.compose.LocalGuiLocale
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The large map lets tall buildings throw shadows in the modern mode, with a GPU, when on. */
@OptIn(ExperimentalTestApi::class)
class CityMapBuildingShadowsTest {
  private val city = builtCity()

  /** The pixels of the map with these settings. */
  private fun pixels(
    shadows: Boolean = true,
    gpu: Boolean = true,
    night: Boolean = false,
    tower: Boolean = true,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      // the software renderer interprets the tile shader, so the test lets little time pass
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.buildingShadows = shadows
      if (night) {
        state.tint = NightTint.night()
      }
      city.cityMap.setTile(3, 3, if (tower) NUCLEAR else DIRT)
      city.cityMap.setTile(4, 4, ROADS)
      setContent {
        CompositionLocalProvider(
          LocalGuiLocale provides Locale.ENGLISH,
          LocalGpuRendering provides gpu,
        ) {
          Box(Modifier.size(160.dp, 160.dp)) { CityMap(state) }
        }
      }
      mainClock.advanceTimeBy(100)
      result = onNodeWithTag("map").captureToImage().toPixelMap().buffer
    }
    return result
  }

  @Test
  fun `draws the shadows only when they are switched on`() {
    assertThat(pixels()).isNotEqualTo(pixels(shadows = false))
  }

  @Test
  fun `draws no shadow by night`() {
    assertThat(pixels(night = true)).isEqualTo(pixels(shadows = false, night = true))
  }

  @Test
  fun `leaves the map as it is without a GPU`() {
    assertThat(pixels(gpu = false)).isEqualTo(pixels(shadows = false, gpu = false))
  }

  @Test
  fun `draws nothing more where no building is tall`() {
    assertThat(pixels(tower = false)).isEqualTo(pixels(shadows = false, tower = false))
  }
}
