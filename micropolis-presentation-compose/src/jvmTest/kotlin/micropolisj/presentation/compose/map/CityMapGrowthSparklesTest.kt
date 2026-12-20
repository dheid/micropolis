package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import java.util.Random
import micropolisj.foundation.map.TileConstants
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.motion.GrowthSparkles
import micropolisj.presentation.client.particle.ParticleSource
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The map answers a zone that grew with sparkles, as far as it is allowed. */
class CityMapGrowthSparklesTest {
  private val city = City(Random(1))
  private val state = CityMapState(city.mapSource, TILE, StoppedTimer)
  private val grown: Char = (TileConstants.RZB + ZONE_TILES)

  init {
    // Compose registers its graphics with the first scene; a picture made before fails
    ImageComposeScene(1, 1) {}.close()
    city.cityMap.setTile(ZONE_X, ZONE_Y, TileConstants.RZB)
    state.view.resize(VIEW_PIXELS, VIEW_PIXELS)
    state.showMotion(true)
  }

  private fun dotsOf(source: ParticleSource?): Int {
    var dots = 0
    source?.forEach { _, _, _, _ -> dots++ }
    return dots
  }

  /** The zone grows, which the city reports to the layer of the map. */
  private fun zoneGrows(layer: MapLayer = state.layerOf(city.mapSource)) {
    city.cityMap.setTile(ZONE_X, ZONE_Y, grown)
    layer.tileChanged(ZONE_X, ZONE_Y)
  }

  @Test
  fun `shows five sparkles above a zone that grew`() {
    state.growthSparkles = true
    zoneGrows()
    val sparkles = state.particlesToShow(gpu = true)
    sparkles?.advance(100)

    assertThat(dotsOf(sparkles)).isEqualTo(GrowthSparkles.SPARKLES)
  }

  @Test
  fun `shows no sparkle a second after the zone grew`() {
    state.growthSparkles = true
    zoneGrows()
    val sparkles = state.particlesToShow(gpu = true)
    sparkles?.advance(1000)

    assertThat(dotsOf(sparkles)).isZero()
  }

  @Test
  fun `needs no frame after the sparkles are gone`() {
    state.growthSparkles = true
    zoneGrows()
    val sparkles = state.particlesToShow(gpu = true)
    sparkles?.advance(1000)

    assertThat(sparkles?.isSettled).isTrue()
  }

  @Test
  fun `shows nothing while the switch is off`() {
    zoneGrows()

    assertThat(state.particlesToShow(gpu = true)).isNull()
  }

  @Test
  fun `shows nothing without a GPU`() {
    state.growthSparkles = true
    zoneGrows()

    assertThat(state.particlesToShow(gpu = false)).isNull()
  }

  @Test
  fun `shows nothing with reduced motion`() {
    state.growthSparkles = true
    state.setReducedMotion(true)
    zoneGrows()

    assertThat(dotsOf(state.particlesToShow(gpu = true))).isZero()
  }

  @Test
  fun `shows nothing while the game is paused`() {
    state.growthSparkles = true
    state.showMotion(false)
    zoneGrows()

    assertThat(dotsOf(state.particlesToShow(gpu = true))).isZero()
  }

  @Test
  fun `shows nothing for the zones of a city that was just loaded`() {
    state.growthSparkles = true
    val loaded = City(Random(2))
    loaded.cityMap.setTile(ZONE_X, ZONE_Y, grown)
    state.showCity(loaded.mapSource)
    state.layerOf(loaded.mapSource).tileChanged(ZONE_X, ZONE_Y)

    assertThat(dotsOf(state.particlesToShow(gpu = true))).isZero()
  }

  @Test
  fun `wakes the particle layer when a zone grew`() {
    state.growthSparkles = true
    val before = state.growthCalls
    zoneGrows()

    assertThat(state.growthCalls).isGreaterThan(before)
  }

  @Test
  fun `does not wake the particle layer for a tile that is no growth`() {
    state.growthSparkles = true
    val layer = state.layerOf(city.mapSource)
    val before = state.growthCalls
    city.cityMap.setTile(ZONE_X, ZONE_Y, TileConstants.RUBBLE)
    layer.tileChanged(ZONE_X, ZONE_Y)

    assertThat(state.growthCalls).isEqualTo(before)
  }

  private companion object {
    const val ZONE_X = 5
    const val ZONE_Y = 5
    const val ZONE_TILES = 9
    const val VIEW_PIXELS = 20 * TILE
  }
}
