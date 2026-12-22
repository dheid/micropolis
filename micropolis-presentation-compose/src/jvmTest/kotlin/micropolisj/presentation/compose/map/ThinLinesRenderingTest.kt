package micropolisj.presentation.compose.map

import java.awt.image.BufferedImage
import java.util.Random
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val ACROSS = 8
private const val LAST_TILE = 63

/** The dark ground of the tiles has a luminance of 16. */
private const val DARK = 24

/**
 * A line one pixel wide in a tile of 32 pixels stays on the map zoomed out, wherever it lies: its
 * light is averaged and no pixel is left out, with and without a GPU.
 */
class ThinLinesRenderingTest {
  // the tiles of the terrain sheet; the others in between are drawn from other sheets
  private val tiles =
    (0..LAST_TILE).filter { TileFrames.load().layersOf(it).first().image() == "terrain" }
  private val city = City(Random(7))
  private val layer = layerOf(city, sheets = TileSheets(lineSet))

  init {
    tiles.forEachIndexed { place, tile ->
      city.cityMap.setTile(place % ACROSS, place / ACROSS, tile.toChar())
    }
  }

  private fun drawn(tile: Int, byShader: Boolean, scaling: MapScaling): BufferedImage {
    val scene =
      sceneOf(
        layer,
        tileSize = tile,
        scaling = scaling,
        sprites = emptyArray(),
        tilesByShader = byShader,
      )
    return rendered(scene, ACROSS * tile, ACROSS * tile)
  }

  /** The tiles whose line is gone somewhere along its way. */
  private fun brokenLines(
    tile: Int,
    byShader: Boolean,
    scaling: MapScaling = MapScaling.PIXELATED,
  ): List<Int> {
    val picture = drawn(tile, byShader, scaling)
    return tiles.filterIndexed { place, number ->
      val left = place % ACROSS * tile
      val top = place / ACROSS * tile
      (0 until tile).any { along ->
        (0 until tile).none { across ->
          val x = if (number < FINE_TILE) across else along
          val y = if (number < FINE_TILE) along else across
          picture.channels(left + x, top + y)[0] > DARK
        }
      }
    }
  }

  @Test
  fun `no line breaks at half the size`() {
    assertThat(brokenLines(16, byShader = false)).isEmpty()
  }

  @Test
  fun `no line breaks at a quarter of the size`() {
    assertThat(brokenLines(8, byShader = false)).isEmpty()
  }

  @Test
  fun `no line breaks at the zoom levels between`() {
    assertThat(brokenLines(12, byShader = false) + brokenLines(24, byShader = false)).isEmpty()
  }

  @Test
  fun `no line breaks at half the size with smooth scaling`() {
    assertThat(brokenLines(16, byShader = false, MapScaling.SMOOTH)).isEmpty()
  }

  @Test
  fun `no line breaks at a quarter of the size with smooth scaling`() {
    assertThat(brokenLines(8, byShader = false, MapScaling.SMOOTH)).isEmpty()
  }

  @Test
  fun `no line breaks at half the size on a GPU`() {
    assertThat(brokenLines(16, byShader = true)).isEmpty()
  }

  @Test
  fun `no line breaks at a quarter of the size on a GPU`() {
    assertThat(brokenLines(8, byShader = true)).isEmpty()
  }

  @Test
  fun `no line breaks at the zoom levels between on a GPU`() {
    assertThat(brokenLines(12, byShader = true) + brokenLines(24, byShader = true)).isEmpty()
  }
}
