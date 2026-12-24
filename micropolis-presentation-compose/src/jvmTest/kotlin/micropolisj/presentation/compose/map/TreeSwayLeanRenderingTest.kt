package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import micropolisj.foundation.map.TileConstants.WOODS
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.map.MapMotion
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TILES = 4
private const val SIZE = TILES * TILE
private const val CYCLE_LOOPS = 32
private const val GREEN = 8
private const val ALL_BITS = 0xff

// in pixels; the crowns lean by about a quarter of a pixel on average, and not at all without wind
private const val CLEARLY = 0.1

/** The crowns of the woods lean the way the wind blows to. */
class TreeSwayLeanRenderingTest {
  private val city = builtCity()

  private fun layer(): MapLayer {
    registerGraphics()
    for (y in 0 until TILES) {
      for (x in 0 until TILES) {
        city.cityMap.setTile(x, y, WOODS.code.toChar())
      }
    }
    return MapLayer(
      city.mapSource,
      MapMotion(StoppedTimer) {},
      TileFrames.load(),
      CLASSIC_SHEETS,
      TileTints.none(),
    )
  }

  private fun greens(layer: MapLayer, lean: Int, sway: Boolean): IntArray {
    val scene =
      sceneOf(
        layer,
        IntOffset.Zero,
        tilesByShader = true,
        swayingTrees = sway,
        treeLean = lean,
      )
    return rendered(scene, SIZE, SIZE)
      .getRGB(0, 0, SIZE, SIZE, null, 0, SIZE)
      .map { it shr GREEN and ALL_BITS }
      .toIntArray()
  }

  /**
   * How many pixels to the right the woods lie on average over a cycle of the wave, as far as the
   * differences to the still picture tell (a picture moved by d differs by -d times its slope).
   */
  private fun movedRight(lean: Int): Double {
    val layer = layer()
    val still = greens(layer, lean, sway = false)
    var product = 0.0
    var slopes = 0.0
    repeat(CYCLE_LOOPS) {
      val shown = greens(layer, lean, sway = true)
      for (at in 1 until SIZE * SIZE - 1) {
        if (at % SIZE in 1 until SIZE - 1) {
          val slope = (still[at + 1] - still[at - 1]) / 2.0
          product += (shown[at] - still[at]) * slope
          slopes += slope * slope
        }
      }
      layer.tilesAnimated()
    }
    return -product / slopes
  }

  @Test
  fun `the crowns lean to the right in a wind to the east`() {
    assertThat(movedRight(1)).isGreaterThan(CLEARLY)
  }

  @Test
  fun `the crowns lean to the left in a wind to the west`() {
    assertThat(movedRight(-1)).isLessThan(-CLEARLY)
  }

  @Test
  fun `the crowns swing to both sides alike in a wind to the north or south`() {
    assertThat(movedRight(0)).isBetween(-CLEARLY, CLEARLY)
  }
}
