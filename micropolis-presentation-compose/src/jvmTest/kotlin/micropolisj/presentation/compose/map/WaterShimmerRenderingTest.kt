package micropolisj.presentation.compose.map

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.unit.IntOffset
import micropolisj.foundation.map.TileConstants.REDGE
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
private const val SHORE = 5
private const val CHANNEL_MASK = 0xff
private const val CHANNEL_BITS = 8
private const val COLOR_CHANNELS = 3
private const val DARKEST_SWELL = 0.96

/** The water of the modern mode shimmers; the pictures are compared on the same machine. */
class WaterShimmerRenderingTest {
  private val city = builtCity()

  private fun layer(tile: Int, reducedMotion: Boolean = false): MapLayer {
    ImageComposeScene(1, 1) {}.close()
    for (y in 0 until TILES) {
      for (x in 0 until TILES) {
        city.cityMap.setTile(x, y, tile.toChar())
      }
    }
    val motion = MapMotion(StoppedTimer) {}
    motion.setReducedMotion(reducedMotion)
    return MapLayer(city.mapSource, motion, TileFrames.load(), TileSheets(), TileTints.none())
  }

  private fun pixels(
    layer: MapLayer,
    loops: Int = 0,
    shimmer: Boolean = true,
    byShader: Boolean = true,
    size: Int = SIZE,
  ): IntArray {
    repeat(loops) { layer.tilesAnimated() }
    val scene = sceneOf(layer, IntOffset.Zero, tilesByShader = byShader, waterShimmer = shimmer)
    return rendered(scene, size, size).getRGB(0, 0, size, size, null, 0, size)
  }

  @Test
  fun `river water differs between the loop frames 0 and 4`() {
    val layer = layer(RIVER.code)
    val first = pixels(layer)

    assertThat(pixels(layer, loops = 4)).isNotEqualTo(first)
  }

  @Test
  fun `river water is the same at the loop frames 0 and 32`() {
    val layer = layer(RIVER.code)
    val first = pixels(layer)

    assertThat(pixels(layer, loops = 32)).isEqualTo(first)
  }

  @Test
  fun `a road keeps its pixels`() {
    val layer = layer(ROADS.code)

    assertThat(pixels(layer, loops = 4)).isEqualTo(pixels(layer, shimmer = false))
  }

  @Test
  fun `a shore tile keeps its pixels`() {
    val layer = layer(SHORE)

    assertThat(pixels(layer, loops = 4)).isEqualTo(pixels(layer, shimmer = false))
  }

  @Test
  fun `no water pixel gets much darker`() {
    val layer = layer(REDGE.code)
    val still = pixels(layer, shimmer = false)
    val moved = pixels(layer, loops = 4)

    assertThat(still.indices).allMatch { place ->
      (0 until COLOR_CHANNELS).all { channel ->
        val shift = channel * CHANNEL_BITS
        (moved[place] shr shift and CHANNEL_MASK) >=
          (still[place] shr shift and CHANNEL_MASK) * DARKEST_SWELL - 1
      }
    }
  }

  @Test
  fun `the pattern does not repeat from tile to tile`() {
    val shown = pixels(layer(RIVER.code))
    val tileAt = { left: Int ->
      (0 until TILE).flatMap { y -> (0 until TILE).map { x -> shown[y * SIZE + left + x] } }
    }

    assertThat(tileAt(0)).isNotEqualTo(tileAt(TILE))
  }

  @Test
  fun `the chunks draw still water`() {
    val layer = layer(RIVER.code)

    assertThat(pixels(layer, byShader = false))
      .isEqualTo(pixels(layer, shimmer = false, byShader = false))
  }

  @Test
  fun `with reduced motion the water stands still`() {
    val layer = layer(RIVER.code, reducedMotion = true)
    val first = pixels(layer)

    assertThat(pixels(layer, loops = 4)).isEqualTo(first)
  }
}
