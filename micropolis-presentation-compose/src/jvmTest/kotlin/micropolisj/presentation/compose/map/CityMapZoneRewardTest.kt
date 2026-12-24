package micropolisj.presentation.compose.map

import java.util.Random
import java.util.function.Consumer
import micropolisj.foundation.map.CityLocation
import micropolisj.foundation.map.TileConstants
import micropolisj.gameplay.City
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** Who hears of a zone in view that rose a step, and whether a bird is over a tile. */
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

  /** The birds fly over the water, one step at a time, until one of them is over a tile. */
  private fun birdOverTheWater(): CityLocation? {
    city.cityMap.setTile(ZONE_X, ZONE_Y, TileConstants.RIVER)
    state.wildlife = true
    val birds = checkNotNull(state.particlesToShow(gpu = true))
    repeat(STEPS) {
      birds.advance(STEP_MILLIS)
      val over =
        (0 until VIEW_TILES * VIEW_TILES)
          .map { CityLocation(it % VIEW_TILES, it / VIEW_TILES) }
          .firstOrNull { state.hasBirdAt(it.x, it.y) }
      if (over != null) {
        return over
      }
    }
    return null
  }

  @Test
  fun `finds a bird of the flock over a tile`() {
    assertThat(birdOverTheWater()).isNotNull()
  }

  @Test
  fun `finds no bird while the birds are not shown`() {
    val bird = checkNotNull(birdOverTheWater())
    state.wildlife = false

    assertThat(state.hasBirdAt(bird.x, bird.y)).isFalse()
  }

  private companion object {
    const val ZONE_X = 5
    const val ZONE_Y = 5
    const val ZONE_TILES = 9
    const val VIEW_TILES = 20
    const val VIEW_PIXELS = VIEW_TILES * TILE
    const val STEPS = 100
    const val STEP_MILLIS = 500
  }
}
