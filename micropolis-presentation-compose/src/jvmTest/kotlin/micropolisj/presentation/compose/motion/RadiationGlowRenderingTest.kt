package micropolisj.presentation.compose.motion

import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.RADTILE
import micropolisj.presentation.client.maplook.motion.RadiationGlow
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val WASTE_COLUMN = 5
private const val WASTE_ROW = 5

/** The glow as the shader draws it; Skia runs it without a GPU too. */
class RadiationGlowRenderingTest {
  private val city = builtCity()

  private fun contaminate(): MapLayer {
    city.cityMap.setTile(WASTE_COLUMN, WASTE_ROW, RADTILE)
    return layerOf(city)
  }

  private fun view(layer: MapLayer, glowing: Boolean, millis: Int = 0): BufferedImage =
    rendered(
      sceneOf(layer, sprites = emptyArray(), radiation = glowing, radiationMillis = millis),
      VIEW,
      VIEW,
    )

  /** The middle of the tile [tiles] columns right of the waste. */
  private fun beside(tiles: Int): Pair<Int, Int> =
    ((WASTE_COLUMN + tiles) * TILE + TILE / 2) to (WASTE_ROW * TILE + TILE / 2)

  private fun channel(color: Int, shift: Int): Int = color shr shift and 0xff

  private fun gain(on: BufferedImage, off: BufferedImage, shift: Int, at: Pair<Int, Int>): Int =
    channel(on.getRGB(at.first, at.second), shift) - channel(off.getRGB(at.first, at.second), shift)

  @Test
  fun `lights a pixel next to the waste green`() {
    val layer = contaminate()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(gain(on, off, 8, beside(1))).isPositive()
  }

  @Test
  fun `lights it more green than red`() {
    val layer = contaminate()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(gain(on, off, 8, beside(1))).isGreaterThan(gain(on, off, 16, beside(1)))
  }

  @Test
  fun `lights it more green than blue`() {
    val layer = contaminate()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(gain(on, off, 8, beside(1))).isGreaterThan(gain(on, off, 0, beside(1)))
  }

  @Test
  fun `leaves a pixel three tiles away as it is`() {
    val layer = contaminate()

    assertThat(view(layer, true).getRGB(beside(4).first, beside(4).second))
      .isEqualTo(view(layer, false).getRGB(beside(4).first, beside(4).second))
  }

  @Test
  fun `never darkens a pixel`() {
    val layer = contaminate()
    val on = view(layer, true)
    val off = view(layer, false)

    val darkest =
      (0 until VIEW).minOf { y ->
        (0 until VIEW).minOf { x -> listOf(16, 8, 0).minOf { gain(on, off, it, x to y) } }
      }

    assertThat(darkest).isGreaterThanOrEqualTo(0)
  }

  @Test
  fun `pulses over time`() {
    val layer = contaminate()

    assertThat(view(layer, true, 0).getRGB(beside(1).first, beside(1).second))
      .isNotEqualTo(
        view(layer, true, RadiationGlow.PULSE_MILLIS / 4).getRGB(beside(1).first, beside(1).second)
      )
  }

  @Test
  fun `draws the same picture at the same time`() {
    val layer = contaminate()

    assertThat(view(layer, true, 600).getRGB(beside(1).first, beside(1).second))
      .isEqualTo(view(layer, true, 600).getRGB(beside(1).first, beside(1).second))
  }

  @Test
  fun `adds at most the strength to a channel`() {
    val layer = contaminate()
    val on = view(layer, true)
    val off = view(layer, false)

    val most = (0 until VIEW).maxOf { y -> (0 until VIEW).maxOf { x -> gain(on, off, 8, x to y) } }

    assertThat(most).isLessThanOrEqualTo(Math.round(RadiationGlow.STRENGTH * 255) + 1)
  }

  @Test
  fun `stops glowing when the waste is cleaned`() {
    val layer = contaminate()
    city.cityMap.setTile(WASTE_COLUMN, WASTE_ROW, DIRT)
    layer.tileChanged(WASTE_COLUMN, WASTE_ROW)

    assertThat(view(layer, true).getRGB(beside(1).first, beside(1).second))
      .isEqualTo(view(layer, false).getRGB(beside(1).first, beside(1).second))
  }

  @Test
  fun `draws nothing in a city without radiation`() {
    val layer = layerOf(city)

    assertThat(view(layer, true).getRGB(beside(1).first, beside(1).second))
      .isEqualTo(view(layer, false).getRGB(beside(1).first, beside(1).second))
  }
}
