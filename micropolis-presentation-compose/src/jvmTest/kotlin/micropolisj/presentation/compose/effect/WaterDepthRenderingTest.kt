package micropolisj.presentation.compose.effect

import java.awt.image.BufferedImage
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.presentation.client.maplook.terrain.WaterDepth
import micropolisj.presentation.compose.map.MapLayer
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.builtCity
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.rendered
import micropolisj.presentation.compose.map.sceneOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val LAKE_FIRST = 3
private const val LAKE_LAST = 16
private const val RIVER_COLUMN = 20
private const val NEAR_SHORE = LAKE_FIRST + 1
private const val DEEP = 9
private const val ROW = 9
private const val PERCENT = 100

/** The depth of the water as the shader draws it; Skia runs it without a GPU too. */
class WaterDepthRenderingTest {
  private val city = builtCity()

  /** A lake of 14 by 14 tiles and a river one tile wide, in land. */
  private fun built(): MapLayer {
    for (y in LAKE_FIRST..LAKE_LAST) {
      for (x in LAKE_FIRST..LAKE_LAST) {
        city.cityMap.setTile(x, y, RIVER)
      }
      city.cityMap.setTile(RIVER_COLUMN, y, RIVER)
    }
    return layerOf(city)
  }

  private fun view(
    layer: MapLayer,
    depth: Boolean,
    level: Float = 0f,
    millis: Int = 0,
  ): BufferedImage =
    rendered(
      sceneOf(
        layer,
        sprites = emptyArray(),
        waterDepth = depth,
        glitterLevel = level,
        glitterMillis = millis,
      ),
      VIEW,
      VIEW,
    )

  private fun brightness(image: BufferedImage, column: Int, row: Int): Int {
    val color = image.getRGB(column * TILE + TILE / 2, row * TILE + TILE / 2)
    return (color shr 16 and 0xff) + (color shr 8 and 0xff) + (color and 0xff)
  }

  private fun darkening(layer: MapLayer, column: Int, row: Int): Int =
    brightness(view(layer, false), column, row) - brightness(view(layer, true), column, row)

  private fun lakePixels(image: BufferedImage): List<Int> =
    (LAKE_FIRST * TILE until (LAKE_LAST + 1) * TILE).flatMap { y ->
      (LAKE_FIRST * TILE until (LAKE_LAST + 1) * TILE).map { x -> image.getRGB(x, y) }
    }

  @Test
  fun `water 6 tiles from land is darker than water 1 tile from the shore`() {
    val layer = built()

    assertThat(darkening(layer, DEEP, ROW)).isGreaterThan(darkening(layer, NEAR_SHORE, ROW))
  }

  @Test
  fun `leaves a land pixel exactly as it is`() {
    val layer = built()

    assertThat(view(layer, true).getRGB(TILE / 2, TILE / 2))
      .isEqualTo(view(layer, false).getRGB(TILE / 2, TILE / 2))
  }

  @Test
  fun `keeps a river one tile wide lighter than the middle of the lake`() {
    val layer = built()

    assertThat(darkening(layer, RIVER_COLUMN, ROW)).isLessThan(darkening(layer, DEEP, ROW) / 2)
  }

  @Test
  fun `lets two pictures half a period apart differ in under one percent of the water`() {
    val layer = built()
    val first = lakePixels(view(layer, true, level = 1f, millis = 0))
    val second = lakePixels(view(layer, true, level = 1f, millis = WaterDepth.GLITTER_MILLIS / 2))

    val differing = first.zip(second).count { (a, b) -> a != b }

    assertThat(differing * PERCENT).isLessThan(first.size)
  }

  @Test
  fun `glitters on water by day`() {
    val layer = built()

    assertThat(lakePixels(view(layer, true, level = 1f)))
      .isNotEqualTo(lakePixels(view(layer, true, level = 0f)))
  }

  @Test
  fun `glitters at no time at night`() {
    val layer = built()

    assertThat(lakePixels(view(layer, true, level = 0f, millis = 0)))
      .isEqualTo(lakePixels(view(layer, true, level = 0f, millis = 500)))
  }
}
