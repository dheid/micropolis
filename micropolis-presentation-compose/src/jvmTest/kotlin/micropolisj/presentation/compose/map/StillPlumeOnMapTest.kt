package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import micropolisj.foundation.view.MapSource
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.motion.ChimneyTiles
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val PLANT_PIXELS = 160

/** The first column and row of the part of the map that shows the coal power plant. */
private const val FIRST_COLUMN = 16
private const val FIRST_ROW = 20

/**
 * The large map of the modern mode shows a still plume over a working coal power plant wherever the
 * moving smoke does not run.
 */
@OptIn(ExperimentalTestApi::class)
class StillPlumeOnMapTest {
  private val city: MapSource = builtCity().mapSource

  /**
   * Whether the tile above the chimney of the plant, which only a plume reaches, looks other than
   * bare dirt.
   */
  private fun plumeShows(
    graphics: GraphicsSet = GraphicsSet.modern(),
    gpu: Boolean = false,
    setUp: CityMapState.() -> Unit = {},
  ): Boolean {
    var shows = false
    runComposeUiTest {
      mainClock.autoAdvance = false
      val state = CityMapState(city, TILE, StoppedTimer)
      state.graphics = graphics
      state.setUp()
      val curtain = Curtain()
      setContent { SmallMap(state, gpu, PLANT_PIXELS, curtain = curtain) }
      curtain.pass(mainClock, 100)
      state.view.scrollTo(FIRST_COLUMN * TILE, FIRST_ROW * TILE)
      curtain.pass(mainClock, 100)
      val pixels = onNodeWithTag("map").captureToImage().toPixelMap()
      val (column, row) = chimney()
      val left = (column - FIRST_COLUMN) * TILE
      val top = (row - 1 - FIRST_ROW) * TILE
      // the upper left tile of the view is bare dirt
      shows =
        (0 until TILE * TILE).any {
          pixels[left + it % TILE, top + it / TILE] != pixels[it % TILE, it / TILE]
        }
    }
    return shows
  }

  private fun chimney(): Pair<Int, Int> =
    (FIRST_ROW until city.tiles().height)
      .asSequence()
      .flatMap { y -> (FIRST_COLUMN until city.tiles().width).asSequence().map { it to y } }
      .first { (x, y) -> ChimneyTiles.smokes(city.tiles(), x, y) }

  @Test
  fun `shows a plume without a GPU`() {
    assertThat(plumeShows { chimneySmoke = true }).isTrue
  }

  @Test
  fun `shows a plume with reduced motion`() {
    assertThat(
        plumeShows(gpu = true) {
          chimneySmoke = true
          setReducedMotion(true)
        }
      )
      .isTrue
  }

  @Test
  fun `shows a plume with the switch of the smoke off`() {
    assertThat(plumeShows(gpu = true)).isTrue
  }

  @Test
  fun `shows no plume in the classic mode`() {
    assertThat(plumeShows(GraphicsSet.classic())).isFalse
  }
}
