package micropolisj.presentation.compose.motion

import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileConstants.FIRE
import micropolisj.foundation.map.TileConstants.RUBBLE
import micropolisj.presentation.client.maplook.motion.FireLight
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

// as small as holds the fire and the pixel four tiles away, because the shader runs for every pixel
private const val VIEW = 8 * TILE
private const val FIRE_COLUMN = 3
private const val FIRE_ROW = 3

/** The glow as the shader draws it; Skia runs it without a GPU too. */
class FireGlowRenderingTest {
  private val city = builtCity()

  private fun burn(x: Int = FIRE_COLUMN, y: Int = FIRE_ROW): MapLayer {
    city.cityMap.setTile(x, y, FIRE)
    return layerOf(city)
  }

  private fun view(layer: MapLayer, glowing: Boolean, millis: Int = 0): BufferedImage =
    rendered(
      sceneOf(layer, sprites = emptyArray(), fireLight = glowing, fireMillis = millis),
      VIEW,
      VIEW,
    )

  /** The middle of the tile [tiles] columns right of the fire. */
  private fun beside(tiles: Int): Pair<Int, Int> =
    ((FIRE_COLUMN + tiles) * TILE + TILE / 2) to (FIRE_ROW * TILE + TILE / 2)

  private fun channel(color: Int, shift: Int): Int = color shr shift and 0xff

  private fun gain(on: BufferedImage, off: BufferedImage, shift: Int, at: Pair<Int, Int>): Int =
    channel(on.getRGB(at.first, at.second), shift) - channel(off.getRGB(at.first, at.second), shift)

  @Test
  fun `lights the tile beside a fire`() {
    val layer = burn()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(listOf(16, 8, 0).sumOf { gain(on, off, it, beside(-1)) }).isPositive()
  }

  @Test
  fun `lights it more red than blue`() {
    val layer = burn()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(gain(on, off, 16, beside(-1))).isGreaterThan(gain(on, off, 0, beside(-1)))
  }

  @Test
  fun `leaves a pixel four tiles away as it is`() {
    val layer = burn()

    assertThat(view(layer, true).getRGB(beside(4).first, beside(4).second))
      .isEqualTo(view(layer, false).getRGB(beside(4).first, beside(4).second))
  }

  @Test
  fun `never darkens a pixel`() {
    val layer = burn()
    val on = view(layer, true)
    val off = view(layer, false)

    val darkest =
      (0 until VIEW).minOf { y ->
        (0 until VIEW).minOf { x -> listOf(16, 8, 0).minOf { gain(on, off, it, x to y) } }
      }

    assertThat(darkest).isGreaterThanOrEqualTo(0)
  }

  @Test
  fun `flickers over time`() {
    val layer = burn()

    assertThat(view(layer, true, 0).getRGB(beside(-1).first, beside(-1).second))
      .isNotEqualTo(view(layer, true, FLICKERED).getRGB(beside(-1).first, beside(-1).second))
  }

  @Test
  fun `draws the same picture at the same time`() {
    val layer = burn()

    assertThat(view(layer, true, FLICKERED).getRGB(beside(-1).first, beside(-1).second))
      .isEqualTo(view(layer, true, FLICKERED).getRGB(beside(-1).first, beside(-1).second))
  }

  @Test
  fun `adds at most the strength to a channel`() {
    val layer = burn()
    val on = view(layer, true)
    val off = view(layer, false)

    val most =
      (0 until VIEW).maxOf { y ->
        (0 until VIEW).maxOf { x -> gain(on, off, 16, x to y) }
      }

    assertThat(most).isLessThanOrEqualTo(Math.round(FireLight.STRENGTH * 255) + 1)
  }

  @Test
  fun `stops glowing when the fire is put out`() {
    val layer = burn()
    city.cityMap.setTile(FIRE_COLUMN, FIRE_ROW, RUBBLE)
    layer.tileChanged(FIRE_COLUMN, FIRE_ROW)

    assertThat(view(layer, true).getRGB(beside(-1).first, beside(-1).second))
      .isEqualTo(view(layer, false).getRGB(beside(-1).first, beside(-1).second))
  }

  @Test
  fun `draws nothing in a city without fire`() {
    val layer = layerOf(city)

    assertThat(view(layer, true).getRGB(beside(-1).first, beside(-1).second))
      .isEqualTo(view(layer, false).getRGB(beside(-1).first, beside(-1).second))
  }

  private companion object {
    /** A time at which the fire at the spot flickers otherwise than at 0. */
    const val FLICKERED = 700
  }
}
