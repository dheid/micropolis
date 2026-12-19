package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.foundation.map.TileConstants.FOUNTAIN
import micropolisj.gameplay.City
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val EDGE = 3 * TILE

/** The large map shows the images of a loop, which the city does not know. */
class TileAnimationRenderingTest {
  private val city = fountainCity(0)

  private fun fountainCity(image: Int): City =
    City(Random(1)).also { it.cityMap.setTile(1, 1, (FOUNTAIN.code + image).toChar()) }

  private fun pixels(layer: MapLayer): IntArray =
    drawn(layer, EDGE, EDGE).getRGB(0, 0, EDGE, EDGE, null, 0, EDGE)

  private fun pixelsOfImage(image: Int): IntArray = pixels(layerOf(fountainCity(image)))

  @Test
  fun `draws the next image of a loop`() {
    val layer = layerOf(city)

    layer.tilesAnimated()

    assertThat(pixels(layer)).isEqualTo(pixelsOfImage(1))
  }

  @Test
  fun `starts the loop of a tile that the city placed`() {
    val layer = layerOf(city)
    layer.tilesAnimated()

    layer.tileChanged(1, 1)

    assertThat(pixels(layer)).isEqualTo(pixelsOfImage(0))
  }

  @Test
  fun `starts every loop of a new map`() {
    val layer = layerOf(city)
    layer.tilesAnimated()

    layer.wholeMapChanged()

    assertThat(pixels(layer)).isEqualTo(pixelsOfImage(0))
  }

  @Test
  fun `draws the map once for each frame however many tiles loop`() {
    city.cityMap.setTile(2, 2, FOUNTAIN)
    val layer = layerOf(city)
    val before = layer.tilesVersion

    layer.tilesAnimated()

    assertThat(layer.tilesVersion).isEqualTo(before + 1)
  }
}
