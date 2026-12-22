package micropolisj.presentation.compose.map

import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileView
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val SIDE = 4

/** The center of an industrial zone with a chimney and no smoke loop, and its chimney tile. */
private const val FACTORY = 634
private const val CHIMNEY = 632

/** A factory in the middle of a small map, whose chimney is one tile right and up of its center. */
private class FactoryMap(private val powered: Boolean) : TileView {
  override fun getWidth(): Int = SIDE

  override fun getHeight(): Int = SIDE

  override fun getTile(xpos: Int, ypos: Int): Char =
    when {
      xpos == 1 && ypos == 3 -> FACTORY.toChar()
      xpos == 2 && ypos == 2 -> CHIMNEY.toChar()
      else -> 0.toChar()
    }

  override fun isTilePowered(xpos: Int, ypos: Int): Boolean = powered

  override fun testBounds(xpos: Int, ypos: Int): Boolean =
    xpos in 0 until SIDE && ypos in 0 until SIDE
}

/** The still plumes over the working chimneys of the tiles in view. */
class StillPlumeDrawingTest {
  private fun drawn(
    powered: Boolean = true,
    movingSmoke: (Int, Int) -> Boolean = { _, _ -> false },
  ): BufferedImage =
    picture(SIDE * TILE, SIDE * TILE) {
      drawStillPlumes(FactoryMap(powered), TILE, 0 until SIDE, 0 until SIDE, { 0 }, movingSmoke)
    }

  private fun painted(image: BufferedImage): Int =
    image.getRGB(0, 0, image.width, image.height, null, 0, image.width).count { it != 0 }

  @Test
  fun `draws a plume above the chimney of a powered factory`() {
    // the tile above the chimney, which only the plume reaches
    assertThat(painted(drawn().getSubimage(2 * TILE, TILE, TILE, TILE))).isPositive
  }

  @Test
  fun `draws none over a factory without power`() {
    assertThat(painted(drawn(powered = false))).isZero
  }

  @Test
  fun `draws none over a chimney whose moving smoke is in the air`() {
    assertThat(painted(drawn(movingSmoke = { x, y -> x == 2 && y == 2 }))).isZero
  }
}
