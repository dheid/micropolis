package micropolisj.presentation.compose.map

import java.util.Random
import java.util.function.Consumer
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.TileConstants
import micropolisj.gameplay.City
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Who hears of a zone in view that rose a step, */
class CityMapZoneRewardTest {
  private val city = City(Random(1))
  private val state = CityMapState(city.mapSource, TILE, StoppedTimer)
  private val grown: Char = (TileConstants.RZB + ZONE_TILES)
  private val heard = mutableListOf<CityLocation>()
  private var layer: MapLayer

  init {
    registerGraphics()
    city.cityMap.setTile(ZONE_X, ZONE_Y, TileConstants.RZB)
    state.view.resize(VIEW_PIXELS, VIEW_PIXELS)
    state.growthListener = Consumer { heard.add(it) }
    state.showMotion(true)
    layer = state.layerOf(city.mapSource)
  }

  private fun zoneBecomes(tile: Char) {
    city.cityMap.setTile(ZONE_X, ZONE_Y, tile)
    layer.tileChanged(ZONE_X, ZONE_Y)
  }

  @Test
  fun `tells of a zone that grew while the sparkles are off`() {
    zoneBecomes(grown)

    assertThat(heard).containsExactly(CityLocation(ZONE_X, ZONE_Y))
  }

  @Test
  fun `tells of a zone that grew with reduced motion`() {
    state.setReducedMotion(true)
    zoneBecomes(grown)

    assertThat(heard).hasSize(1)
  }

  @Test
  fun `tells nothing of a zone that only grows back, even after a pause`() {
    zoneBecomes(grown)
    zoneBecomes(TileConstants.RZB)
    state.showMotion(false)
    state.showMotion(true)
    zoneBecomes(grown)

    assertThat(heard).hasSize(1)
  }

  @Test
  fun `tells nothing of the zones of a map that was replaced as a whole`() {
    city.cityMap.setTile(ZONE_X, ZONE_Y, grown)
    layer.wholeMapChanged()
    layer.tileChanged(ZONE_X, ZONE_Y)

    assertThat(heard).isEmpty()
  }

  @Test
  fun `tells nothing of the zones of a city that was just shown`() {
    val loaded = City(Random(2))
    loaded.cityMap.setTile(ZONE_X, ZONE_Y, grown)
    state.showCity(loaded.mapSource)
    state.layerOf(loaded.mapSource).tileChanged(ZONE_X, ZONE_Y)

    assertThat(heard).isEmpty()
  }

  private companion object {
    const val ZONE_X = 5
    const val ZONE_Y = 5
    const val ZONE_TILES = 9
    const val VIEW_PIXELS = 20 * TILE
  }
}
