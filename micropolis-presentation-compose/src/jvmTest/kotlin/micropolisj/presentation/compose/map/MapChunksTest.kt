package micropolisj.presentation.compose.map

import java.util.Random
import micropolisj.gameplay.City
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/**
 * A tile change replaces the picture of its part of the map only, so that little reaches the GPU.
 */
class MapChunksTest {
  private val layer = layerOf(City(Random(1)))

  private fun changedBy(change: () -> Unit): Int {
    val before = layer.chunks.map { it.version }
    change()
    return layer.chunks.map { it.version }.zip(before).count { (after, was) -> after != was }
  }

  @Test
  fun `one tile change marks exactly one chunk as changed`() {
    assertThat(changedBy { layer.tileChanged(CHUNK_TILES + 3, CHUNK_TILES + 3) }).isEqualTo(1)
  }

  @Test
  fun `a tile on the border of a chunk also marks the chunk whose edge it touches`() {
    assertThat(changedBy { layer.tileChanged(CHUNK_TILES - 1, CHUNK_TILES + 3) }).isEqualTo(2)
  }

  @Test
  fun `the chunks cover the whole map once`() {
    assertThat(layer.chunks.sumOf { it.area.width * it.area.height })
      .isEqualTo(layer.city.tiles().width * layer.city.tiles().height * SHEET_TILE * SHEET_TILE)
  }

  @Test
  fun `chunks outside the view are not drawn`() {
    drawn(layer, CHUNK_TILES * TILE / 2, CHUNK_TILES * TILE / 2)

    assertThat(layer.chunks.count { it.hasPicture }).isEqualTo(1)
  }

  @Test
  fun `a changed chunk draws its tiles anew`() {
    drawn(layer, TILE, TILE)

    layer.tileChanged(0, 0)

    assertThat(layer.chunks.first().hasPicture).isFalse()
  }
}
