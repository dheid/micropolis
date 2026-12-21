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

/** The large map darkens the foot of tall buildings in the modern mode, with a GPU, when on. */
@OptIn(ExperimentalTestApi::class)
class CityMapContactShadowsTest {
  private val city = builtCity()

  /** The pixels of the map with these settings. */
  private fun pixels(
    contact: Boolean = true,
    gpu: Boolean = true,
    night: Boolean = false,
    tower: Boolean = true,
  ): IntArray {
    var result = IntArray(0)
    runComposeUiTest {
      // the software renderer interprets the tile shader, so the test lets little time pass
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.contactShadows = contact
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
  fun `draws the contact shadows only when they are switched on`() {
    assertThat(pixels()).isNotEqualTo(pixels(contact = false))
  }

  @Test
  fun `draws the contact shadows by night too`() {
    assertThat(pixels(night = true)).isNotEqualTo(pixels(contact = false, night = true))
  }

  @Test
  fun `leaves the map as it is without a GPU`() {
    assertThat(pixels(gpu = false)).isEqualTo(pixels(contact = false, gpu = false))
  }

  @Test
  fun `draws nothing more where no building is tall`() {
    assertThat(pixels(tower = false)).isEqualTo(pixels(contact = false, tower = false))
  }
}
