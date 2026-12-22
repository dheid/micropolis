package micropolisj.presentation.compose.light

import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val COLUMN = 4
private const val ROAD_ROW = 6
private const val FAR_BELOW = ROAD_ROW + 5
private const val BEYOND_REACH_MILLIS = 700

/** The reflection as the shader draws it; Skia runs it without a GPU too. */
class WaterMirrorRenderingTest {
  private val city = builtCity()

  /** A road along [ROAD_ROW], with water in [COLUMN] above it and below it, and land beside. */
  private fun built(): MapLayer {
    city.cityMap.setTile(COLUMN, ROAD_ROW, ROADS)
    city.cityMap.setTile(COLUMN + 1, ROAD_ROW, ROADS)
    city.cityMap.setTile(COLUMN, ROAD_ROW - 1, RIVER)
    city.cityMap.setTile(COLUMN, ROAD_ROW + 1, RIVER)
    city.cityMap.setTile(COLUMN, FAR_BELOW, RIVER)
    return layerOf(city)
  }

  private fun view(
    layer: MapLayer,
    mirror: Boolean,
    level: Float = 1f,
    lit: Boolean = true,
    millis: Int = 0,
  ): BufferedImage =
    rendered(
      sceneOf(
        layer,
        sprites = emptyArray(),
        nightLights = lit,
        lightLevel = level,
        waterMirror = mirror,
        mirrorMillis = millis,
      ),
      VIEW,
      VIEW,
    )

  private fun middle(column: Int, row: Int): Pair<Int, Int> =
    (column * TILE + TILE / 2) to (row * TILE + TILE / 2)

  private fun rgb(image: BufferedImage, at: Pair<Int, Int>): Int =
    image.getRGB(at.first, at.second) and 0xffffff

  private fun brightness(image: BufferedImage, at: Pair<Int, Int>): Int {
    val color = rgb(image, at)
    return (color shr 16 and 0xff) + (color shr 8 and 0xff) + (color and 0xff)
  }

  @Test
  fun `water below a lit road carries its reflection`() {
    val layer = built()
    val at = middle(COLUMN, ROAD_ROW + 1)

    assertThat(brightness(view(layer, true), at)).isGreaterThan(brightness(view(layer, false), at))
  }

  @Test
  fun `water above the road carries none`() {
    val layer = built()
    val at = middle(COLUMN, ROAD_ROW - 1)

    assertThat(rgb(view(layer, true), at)).isEqualTo(rgb(view(layer, false), at))
  }

  @Test
  fun `water beyond the reach carries none`() {
    val layer = built()
    val at = middle(COLUMN, FAR_BELOW)

    assertThat(rgb(view(layer, true), at)).isEqualTo(rgb(view(layer, false), at))
  }

  @Test
  fun `land below a road carries none`() {
    val layer = built()
    val at = middle(COLUMN + 1, ROAD_ROW + 1)

    assertThat(rgb(view(layer, true), at)).isEqualTo(rgb(view(layer, false), at))
  }

  @Test
  fun `never darkens a pixel`() {
    val layer = built()
    val at = middle(COLUMN, ROAD_ROW + 1)

    assertThat(brightness(view(layer, true), at))
      .isGreaterThanOrEqualTo(brightness(view(layer, false), at))
  }

  @Test
  fun `draws nothing by day`() {
    val layer = built()
    val at = middle(COLUMN, ROAD_ROW + 1)

    assertThat(rgb(view(layer, true, level = 0f), at))
      .isEqualTo(rgb(view(layer, false, level = 0f), at))
  }

  @Test
  fun `draws nothing while the night lights are off`() {
    val layer = built()
    val at = middle(COLUMN, ROAD_ROW + 1)

    assertThat(rgb(view(layer, true, lit = false), at))
      .isEqualTo(rgb(view(layer, false, lit = false), at))
  }

  @Test
  fun `waver moves the reflection with the time`() {
    val layer = built()
    val row = middle(COLUMN, ROAD_ROW + 1).second
    // across the tile, because the waver moves a single pixel by one step at most
    fun line(millis: Int): IntArray =
      view(layer, true, millis = millis).getRGB(COLUMN * TILE, row, TILE, 1, null, 0, TILE)

    assertThat(line(BEYOND_REACH_MILLIS)).isNotEqualTo(line(0))
  }

  @Test
  fun `draws the same picture at the same time`() {
    val layer = built()
    val at = middle(COLUMN, ROAD_ROW + 1)

    assertThat(view(layer, true, millis = BEYOND_REACH_MILLIS).getRGB(at.first, at.second))
      .isEqualTo(view(layer, true, millis = BEYOND_REACH_MILLIS).getRGB(at.first, at.second))
  }
}
