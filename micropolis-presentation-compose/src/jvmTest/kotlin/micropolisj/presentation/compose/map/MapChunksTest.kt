package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.toPixelMap
import java.awt.image.BufferedImage
import java.util.Random
import micropolisj.foundation.map.TileConstants.FOUNTAIN
import micropolisj.gameplay.City
import micropolisj.presentation.compose.map.tile.CHUNK_TILES
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TWO_CHUNKS = 2 * CHUNK_TILES * TILE

/**
 * A tile change replaces the picture of its part of the map only, so that little reaches the GPU.
 */
class MapChunksTest {
  private val city = City(Random(1))
  private val layer = layerOf(city)

  // how many chunks the map renews when it shows the changed tile
  private fun changedBy(x: Int, y: Int): Int = layer.chunksChangedBy {
    layer.tileChanged(x, y)
    drawn(layer, TWO_CHUNKS, TWO_CHUNKS)
  }

  private fun pixels(image: BufferedImage): IntArray =
    image.getRGB(0, 0, image.width, image.height, null, 0, image.width)

  @Test
  fun `one tile change marks exactly one chunk as changed`() {
    assertThat(changedBy(CHUNK_TILES + 3, CHUNK_TILES + 3)).isEqualTo(1)
  }

  @Test
  fun `a tile on the border of a chunk also marks the chunk whose edge it touches`() {
    assertThat(changedBy(CHUNK_TILES - 1, CHUNK_TILES + 3)).isEqualTo(2)
  }

  @Test
  fun `the chunks cover the whole map once`() {
    assertThat(layer.chunks.sumOf { it.area.width * it.area.height })
      .isEqualTo(layer.city.tiles().width * layer.city.tiles().height * TILE * TILE)
  }

  @Test
  fun `chunks outside the view are not drawn`() {
    drawn(layer, CHUNK_TILES * TILE / 2, CHUNK_TILES * TILE / 2)

    assertThat(layer.chunks.count { it.hasPicture }).isEqualTo(1)
  }

  @Test
  fun `tiles far from the view are not drawn into the picture`() {
    drawn(layer, TILE, TILE)

    assertThat(layer.image.toPixelMap(layer.image.width - 1, 0, 1, 1).buffer).containsOnly(0)
  }

  @Test
  fun `a changed chunk draws its tiles anew`() {
    drawn(layer, TILE, TILE)
    city.cityMap.setTile(0, 0, FOUNTAIN)

    layer.tileChanged(0, 0)

    assertThat(pixels(drawn(layer, TILE, TILE))).isEqualTo(pixels(drawn(layerOf(city), TILE, TILE)))
  }
}
