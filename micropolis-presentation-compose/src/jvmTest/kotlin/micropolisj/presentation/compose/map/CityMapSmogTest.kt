package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import java.util.Locale
import micropolisj.foundation.view.CityOverlays
import micropolisj.foundation.view.MapListener
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.compose.LocalGuiLocale
import micropolisj.presentation.compose.effect.FakePollution
import micropolisj.presentation.compose.minimap.Listeners
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The large map draws the haze of the pollution overlay when it is switched on. */
@OptIn(ExperimentalTestApi::class)
class CityMapSmogTest {
  private var pollution = 255
  private val events = Listeners()
  private val state = CityMapState(pollutedCity(), TILE, StoppedTimer)
  private val gpu = mutableStateOf(false)

  private fun pollutedCity(): MapSource {
    val city = builtCity().mapSource
    val haze = FakePollution(60, 50) { _, _ -> pollution }
    val overlays = city.overlays()
    return MapSource(
      city.tiles(),
      CityOverlays(
        haze,
        overlays.crime(),
        overlays.populationDensity(),
        overlays.growthRate(),
        overlays.fireCoverage(),
        overlays.policeCoverage(),
        overlays.landValue(),
        overlays.trafficDensity(),
        overlays.center(),
      ),
      city.sprites(),
      events,
    )
  }

  private fun ComposeUiTest.showMap() {
    setContent {
      CompositionLocalProvider(
        LocalGuiLocale provides Locale.ENGLISH,
        LocalGpuRendering provides gpu.value,
      ) {
        CityMap(state)
      }
    }
  }

  private fun ComposeUiTest.mapPixels(): IntArray {
    waitForIdle()
    return onNodeWithTag("map").captureToImage().toPixelMap().buffer
  }

  private fun ComposeUiTest.switchOn(): IntArray {
    state.smog = true
    return mapPixels()
  }

  @Test
  fun `draws the haze only when it is switched on`() = runComposeUiTest {
    showMap()
    val clean = mapPixels()

    assertThat(switchOn()).isNotEqualTo(clean)
  }

  @Test
  fun `draws the shader with a GPU and the picture without`() = runComposeUiTest {
    showMap()
    val picture = switchOn()

    gpu.value = true

    assertThat(mapPixels()).isNotEqualTo(picture)
  }

  @Test
  fun `keeps the haze until the overlays change`() = runComposeUiTest {
    showMap()
    val polluted = switchOn()

    pollution = 0

    assertThat(mapPixels()).isEqualTo(polluted)
  }

  @Test
  fun `makes the haze anew when the overlays change`() = runComposeUiTest {
    showMap()
    val polluted = switchOn()

    pollution = 0
    events.all.forEach(MapListener::mapOverlayDataChanged)

    assertThat(mapPixels()).isNotEqualTo(polluted)
  }
}
