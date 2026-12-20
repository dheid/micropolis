package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.IntOffset
import micropolisj.foundation.map.TileConstants.FLOOD
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.TileSheets
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TILES = 4
private const val SIZE = TILES * TILE

/** The flood of the modern mode churns; the pictures are compared on the same machine. */
class FloodAnimationRenderingTest {
  private val city = builtCity()

  private fun layer(tile: Char, reducedMotion: Boolean = false): MapLayer {
    ImageComposeScene(1, 1) {}.close()
    for (y in 0 until TILES) {
      for (x in 0 until TILES) {
        city.cityMap.setTile(x, y, tile)
      }
    }
    val motion = MapMotion(StoppedTimer) {}
    motion.setReducedMotion(reducedMotion)
    return MapLayer(city.mapSource, motion, TileFrames.load(), TileSheets(), TileTints.none())
  }

  private fun pixels(
    layer: MapLayer,
    loops: Int = 0,
    flood: Boolean = true,
    water: Boolean = false,
    byShader: Boolean = true,
  ): IntArray {
    repeat(loops) { layer.tilesAnimated() }
    val scene =
      sceneOf(
        layer,
        IntOffset.Zero,
        tilesByShader = byShader,
        waterShimmer = water,
        floodAnimation = flood,
      )
    return rendered(scene, SIZE, SIZE).getRGB(0, 0, SIZE, SIZE, null, 0, SIZE)
  }

  private fun changedPixels(tile: Char): Int {
    val layer = layer(tile)
    val first = pixels(layer, water = true)
    val next = pixels(layer, loops = 1, water = true)
    return first.indices.count { first[it] != next[it] }
  }

  @Test
  fun `the flood differs between the loop frames 0 and 4`() {
    val layer = layer(FLOOD)
    val first = pixels(layer)

    assertThat(pixels(layer, loops = 4)).isNotEqualTo(first)
  }

  @Test
  fun `the flood is the same at the loop frames 0 and 32`() {
    val layer = layer(FLOOD)
    val first = pixels(layer)

    assertThat(pixels(layer, loops = 32)).isEqualTo(first)
  }

  @Test
  fun `the flood is rougher than the river`() {
    assertThat(changedPixels(FLOOD)).isGreaterThan(changedPixels(RIVER))
  }

  @Test
  fun `without the switch the flood is still, with the water shimmering too`() {
    val layer = layer(FLOOD)

    assertThat(pixels(layer, loops = 4, flood = false, water = true))
      .isEqualTo(pixels(layer, flood = false, byShader = false))
  }

  @Test
  fun `a road keeps its pixels`() {
    val layer = layer(ROADS)

    assertThat(pixels(layer, loops = 4)).isEqualTo(pixels(layer, flood = false))
  }

  @Test
  fun `the river does not move by the flood switch`() {
    val layer = layer(RIVER)

    assertThat(pixels(layer, loops = 4)).isEqualTo(pixels(layer, flood = false))
  }

  @Test
  fun `the chunks draw a still flood`() {
    val layer = layer(FLOOD)

    assertThat(pixels(layer, byShader = false))
      .isEqualTo(pixels(layer, flood = false, byShader = false))
  }

  @Test
  fun `with reduced motion the flood stands still`() {
    val layer = layer(FLOOD, reducedMotion = true)
    val first = pixels(layer)

    assertThat(pixels(layer, loops = 4)).isEqualTo(first)
  }
}
