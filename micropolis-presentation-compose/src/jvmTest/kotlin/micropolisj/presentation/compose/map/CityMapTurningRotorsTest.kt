package micropolisj.presentation.compose.map

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.map.TileConstants.WIND_PLANT
import micropolisj.presentation.compose.map.layers.LocalMapProbe
import micropolisj.presentation.compose.map.layers.MapGroup
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val COLUMN = 3
private const val ROW = 3
private const val LATER = 1000L

/** A pixel of the tower of the plant, below the hub. */
private const val TOWER_X = 7
private const val TOWER_Y = 12

/** The large map turns the blades of the wind power plants, when it is switched on. */
@OptIn(ExperimentalTestApi::class)
class CityMapTurningRotorsTest {
  private val city = builtCity()

  private class Shown(val tile: List<Int>, val tower: Int, val drawn: Set<MapGroup>)

  private fun shown(
    on: Boolean = true,
    gpu: Boolean = true,
    running: Boolean = true,
    reduced: Boolean = false,
    plant: Boolean = true,
    powered: Boolean = true,
    later: Long = 0,
  ): Shown {
    var tile = emptyList<Int>()
    var tower = 0
    val counter = MapDrawCounter()
    if (plant) {
      city.cityMap.setTile(COLUMN, ROW, WIND_PLANT)
      city.cityMap.setTilePower(COLUMN, ROW, powered)
    }
    runComposeUiTest {
      mainClock.autoAdvance = false
      val state = CityMapState(city.mapSource, TILE, StoppedTimer)
      state.turningRotors = on
      state.particlesRunning = running
      state.setReducedMotion(reduced)
      setContent {
        CompositionLocalProvider(LocalMapProbe provides counter) { SmallMap(state, gpu) }
      }
      mainClock.advanceTimeBy(300)
      counter.forget()
      mainClock.advanceTimeBy(later)
      val pixels = onNodeWithTag("map").captureToImage().toPixelMap()
      tile = tileOf(pixels)
      tower = pixels.buffer[(ROW * TILE + TOWER_Y) * pixels.width + COLUMN * TILE + TOWER_X]
    }
    return Shown(tile, tower, counter.groups)
  }

  private fun tileOf(pixels: PixelMap): List<Int> =
    (ROW * TILE until (ROW + 1) * TILE).flatMap { y ->
      (COLUMN * TILE until (COLUMN + 1) * TILE).map { x -> pixels.buffer[y * pixels.width + x] }
    }

  @Test
  fun `is off at first`() {
    assertThat(CityMapState(city.mapSource, TILE, StoppedTimer).turningRotors).isFalse()
  }

  @Test
  fun `turns the blades while the game runs`() {
    assertThat(shown(later = LATER).tile).isNotEqualTo(shown().tile)
  }

  @Test
  fun `keeps the tower where it is`() {
    assertThat(shown(later = LATER).tower).isEqualTo(shown().tower)
  }

  @Test
  fun `draws frames for a plant in view`() {
    assertThat(shown(later = LATER).drawn).contains(MapGroup.MOVERS)
  }

  @Test
  fun `draws no frame in a view without a plant`() {
    assertThat(shown(plant = false, later = LATER).drawn).isEmpty()
  }

  @Test
  fun `draws no frame for a plant without power`() {
    assertThat(shown(powered = false, later = LATER).drawn).isEmpty()
  }

  @Test
  fun `draws no frame while the game is paused`() {
    assertThat(shown(running = false, later = LATER).drawn).isEmpty()
  }

  @Test
  fun `draws no frame while the switch is off`() {
    assertThat(shown(on = false, later = LATER).drawn).isEmpty()
  }

  @Test
  fun `draws no frame with reduced motion`() {
    assertThat(shown(reduced = true, later = LATER).drawn).isEmpty()
  }

  @Test
  fun `shows the painted picture of a plant without power`() {
    assertThat(shown(powered = false).tile).isEqualTo(shown(on = false, powered = false).tile)
  }

  @Test
  fun `shows the painted picture with reduced motion`() {
    assertThat(shown(reduced = true).tile).isEqualTo(shown(on = false, reduced = true).tile)
  }

  @Test
  fun `shows the painted picture without a GPU`() {
    assertThat(shown(gpu = false).tile).isEqualTo(shown(on = false, gpu = false).tile)
  }
}
