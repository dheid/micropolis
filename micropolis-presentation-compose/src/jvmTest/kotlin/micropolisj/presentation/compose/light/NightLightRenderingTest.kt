package micropolisj.presentation.compose.light

import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileConstants.STADIUM
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val ROAD_FIRST = 3
private const val ROAD_LAST = 5
private const val ROAD_ROW = 3
private const val FLOODLIT_COLUMN = 12
private const val RED = 16
private const val GREEN = 8
private const val BLUE = 0

/** The light as the shader draws it; Skia runs it without a GPU too. */
class NightLightRenderingTest {
  private val city = builtCity()

  /** A road along [ROAD_ROW] and a stadium, built before the layer reads the city. */
  private fun built(): MapLayer {
    city.cityMap.setTile(ROAD_FIRST, ROAD_ROW, ROADS)
    city.cityMap.setTile(ROAD_FIRST + 1, ROAD_ROW, ROADS)
    city.cityMap.setTile(ROAD_LAST, ROAD_ROW, ROADS)
    city.cityMap.setTile(FLOODLIT_COLUMN, ROAD_ROW, STADIUM)
    return layerOf(city)
  }

  private fun view(layer: MapLayer, lit: Boolean, level: Float = 1f): BufferedImage =
    rendered(
      sceneOf(layer, sprites = emptyArray(), nightLights = lit, lightLevel = level),
      VIEW,
      VIEW,
    )

  /** The middle of the tile at [column] and [row]. */
  private fun middle(column: Int, row: Int): Pair<Int, Int> =
    (column * TILE + TILE / 2) to (row * TILE + TILE / 2)

  private fun channel(color: Int, shift: Int): Int = color shr shift and 0xff

  private fun gain(
    on: BufferedImage,
    off: BufferedImage,
    shift: Int,
    at: Pair<Int, Int>,
  ): Int =
    channel(on.getRGB(at.first, at.second), shift) - channel(off.getRGB(at.first, at.second), shift)

  private fun brightness(on: BufferedImage, off: BufferedImage, at: Pair<Int, Int>): Int =
    gain(on, off, RED, at) + gain(on, off, GREEN, at) + gain(on, off, BLUE, at)

  @Test
  fun `lights an empty tile beside a road`() {
    val layer = built()

    assertThat(brightness(view(layer, true), view(layer, false), middle(ROAD_FIRST, ROAD_ROW - 1)))
      .isPositive()
  }

  @Test
  fun `lights the road itself`() {
    val layer = built()

    assertThat(brightness(view(layer, true), view(layer, false), middle(ROAD_FIRST, ROAD_ROW)))
      .isPositive()
  }

  @Test
  fun `leaves a pixel four tiles from any light as it is`() {
    val layer = built()
    val far = middle(ROAD_FIRST + 1, ROAD_ROW + 4)

    assertThat(view(layer, true).getRGB(far.first, far.second))
      .isEqualTo(view(layer, false).getRGB(far.first, far.second))
  }

  @Test
  fun `lights a tile beside a stadium more than one beside a road`() {
    val layer = built()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(brightness(on, off, middle(FLOODLIT_COLUMN, ROAD_ROW - 1)))
      .isGreaterThan(brightness(on, off, middle(ROAD_FIRST, ROAD_ROW - 1)))
  }

  @Test
  fun `makes the lamps warm, so that red gains more than blue`() {
    val layer = built()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(gain(on, off, RED, middle(ROAD_FIRST, ROAD_ROW - 1)))
      .isGreaterThan(gain(on, off, BLUE, middle(ROAD_FIRST, ROAD_ROW - 1)))
  }

  @Test
  fun `spills the light softly, so that it fades with the distance`() {
    val layer = built()
    val on = view(layer, true)
    val off = view(layer, false)

    assertThat(brightness(on, off, middle(ROAD_FIRST, ROAD_ROW - 1)))
      .isGreaterThan(brightness(on, off, middle(ROAD_FIRST, ROAD_ROW - 2)))
  }

  @Test
  fun `lights less while the dusk is young`() {
    val layer = built()
    val off = view(layer, false)
    val at = middle(ROAD_FIRST, ROAD_ROW - 1)

    assertThat(brightness(view(layer, true, 0.4f), off, at))
      .isLessThan(brightness(view(layer, true, 1f), off, at))
  }

  @Test
  fun `draws nothing by day`() {
    val layer = built()
    val at = middle(ROAD_FIRST, ROAD_ROW - 1)

    assertThat(view(layer, true, 0f).getRGB(at.first, at.second))
      .isEqualTo(view(layer, false).getRGB(at.first, at.second))
  }

  @Test
  fun `never darkens a pixel`() {
    val layer = built()
    val on = view(layer, true)
    val off = view(layer, false)

    val darkest =
      (0 until VIEW).minOf { y ->
        (0 until VIEW).minOf { x -> listOf(RED, GREEN, BLUE).minOf { gain(on, off, it, x to y) } }
      }

    assertThat(darkest).isGreaterThanOrEqualTo(0)
  }

  @Test
  fun `draws the same picture twice`() {
    val layer = built()
    val at = middle(ROAD_FIRST, ROAD_ROW - 1)

    assertThat(view(layer, true).getRGB(at.first, at.second))
      .isEqualTo(view(layer, true).getRGB(at.first, at.second))
  }

  @Test
  fun `puts a light out when its road is bulldozed`() {
    val layer = built()
    city.cityMap.setTile(ROAD_FIRST, ROAD_ROW, 0.toChar())
    layer.tileChanged(ROAD_FIRST, ROAD_ROW)
    val at = middle(ROAD_FIRST - 1, ROAD_ROW - 1)

    assertThat(view(layer, true).getRGB(at.first, at.second))
      .isEqualTo(view(layer, false).getRGB(at.first, at.second))
  }
}
