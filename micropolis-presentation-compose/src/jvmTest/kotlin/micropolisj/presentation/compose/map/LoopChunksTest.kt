package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import java.util.Random
import micropolisj.foundation.map.TileConstants.FOUNTAIN
import micropolisj.gameplay.City
import micropolisj.presentation.compose.map.tile.CHUNK_TILES
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val EDGE = 3 * TILE
private const val CHUNK_EDGE = CHUNK_TILES * TILE

// a tile in a chunk far from the origin of the map
private const val FAR_X = 5 * CHUNK_TILES + 1
private const val FAR_Y = 3 * CHUNK_TILES + 1

/**
 * The picture takes the next image of a loop only where and when the map draws it, because a fast
 * city reports several of them for one frame and shows only a part of its tiles.
 */
class LoopChunksTest {

  private fun layerWithFountains(places: List<IntOffset>, image: Int = 0): MapLayer {
    val city = City(Random(1))
    places.forEach { city.cityMap.setTile(it.x, it.y, (FOUNTAIN.code + image).toChar()) }
    return layerOf(city)
  }

  private fun pixelsAround(layer: MapLayer, place: IntOffset): IntArray =
    rendered(sceneOf(layer, IntOffset((place.x - 1) * TILE, (place.y - 1) * TILE)), EDGE, EDGE)
      .getRGB(0, 0, EDGE, EDGE, null, 0, EDGE)

  @Test
  fun `a next image changes no chunk before the map is drawn`() {
    val layer = layerWithFountains(listOf(IntOffset(1, 1)))

    assertThat(layer.chunksChangedBy { layer.tilesAnimated() }).isEqualTo(0)
  }

  @Test
  fun `drawing the map renews only the chunks in view`() {
    val layer = layerWithFountains(listOf(IntOffset(1, 1), IntOffset(FAR_X, FAR_Y)))
    layer.tilesAnimated()

    assertThat(layer.chunksChangedBy { drawn(layer, EDGE, EDGE) }).isEqualTo(1)
  }

  @Test
  fun `several next images renew a chunk once`() {
    val layer = layerWithFountains(listOf(IntOffset(1, 1)))
    val before = layer.chunks.first().version
    repeat(5) { layer.tilesAnimated() }
    drawn(layer, EDGE, EDGE)

    assertThat(layer.chunks.first().version).isEqualTo(before + 1)
  }

  @Test
  fun `a chunk without loops stays as it is`() {
    val layer = layerWithFountains(listOf(IntOffset(FAR_X, FAR_Y)))
    layer.tilesAnimated()

    assertThat(layer.chunksChangedBy { drawn(layer, EDGE, EDGE) }).isEqualTo(0)
  }

  @Test
  fun `a loop that comes into view shows its current image`() {
    val far = IntOffset(FAR_X, FAR_Y)
    val layer = layerWithFountains(listOf(far))
    layer.tilesAnimated()
    drawn(layer, EDGE, EDGE)
    layer.tilesAnimated()

    assertThat(pixelsAround(layer, far))
      .isEqualTo(pixelsAround(layerWithFountains(listOf(far), image = 2), far))
  }

  @Test
  fun `a loop beside the view renews the chunk in view whose border holds its pixels`() {
    val layer = layerWithFountains(listOf(IntOffset(CHUNK_TILES, 1)))
    layer.tilesAnimated()

    assertThat(layer.chunksChangedBy { drawn(layer, CHUNK_EDGE, CHUNK_EDGE) }).isEqualTo(2)
  }

  @Test
  fun `a map drawn anew shows every loop at its current image`() {
    val layer = layerWithFountains(listOf(IntOffset(1, 1)))
    layer.tilesAnimated()
    layer.drawAll()

    assertThat(layer.chunksChangedBy { drawn(layer, EDGE, EDGE) }).isEqualTo(0)
  }
}
