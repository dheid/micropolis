package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TILES = 4
private const val SIZE = TILES * TILE
private const val STEPS = 11

// fire, traffic, fountain and smoke, the loops of 4 and of 8 images
private val LOOPS = intArrayOf(56, 80, 840, 884)

/**
 * The tile shader finds the image of a looping tile itself; it must show what the chunks show, also
 * for loops that started at different frames and after their period.
 */
class LoopShaderRenderingTest {
  private val city = City(Random(1))
  private val layer: MapLayer

  init {
    registerGraphics()
    val motion = MapMotion(StoppedTimer) {}
    layer = MapLayer(city.mapSource, motion, TileFrames.load(), CLASSIC_SHEETS, TileTints.none())
  }

  private fun place(x: Int, tile: Int) {
    for (y in 0 until TILES) {
      city.cityMap.setTile(x, y, tile.toChar())
      layer.tileChanged(x, y)
    }
  }

  private fun pixels(byShader: Boolean, blendShare: Float = 0f): IntArray {
    val scene =
      sceneOf(
        layer,
        tileSize = TILE,
        tilesByShader = byShader,
        blendedAnimations = blendShare > 0f,
        blendShare = blendShare,
      )
    return rendered(scene, SIZE, SIZE).getRGB(0, 0, SIZE, SIZE, null, 0, SIZE)
  }

  // every step one more loop starts, so that no two places are in step
  private fun stepsThatDiffer(): Int =
    (0 until STEPS).count { step ->
      if (step < LOOPS.size) {
        place(step, LOOPS[step])
      }
      layer.tilesAnimated()
      !pixels(byShader = true).contentEquals(pixels(byShader = false))
    }

  @Test
  fun `shows what the chunks show at every step`() {
    assertThat(stepsThatDiffer()).isZero()
  }

  @Test
  fun `blends to the image of the next step`() {
    LOOPS.indices.forEach { place(it, LOOPS[3]) }
    layer.tilesAnimated()
    val blended = pixels(byShader = true, blendShare = 1f)

    layer.tilesAnimated()

    assertThat(blended).isEqualTo(pixels(byShader = false))
  }
}
