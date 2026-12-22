package micropolisj.presentation.compose.map

import androidx.compose.ui.unit.IntOffset
import java.util.Random
import micropolisj.foundation.map.TileConstants.FOUNTAIN
import micropolisj.gameplay.City
import micropolisj.presentation.compose.map.tile.CHUNK_TILES
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val EDGE = 3 * TILE

// a tile in a chunk far from the origin of the map
private val FAR = IntOffset(5 * CHUNK_TILES + 1, 3 * CHUNK_TILES + 1)

/**
 * The picture takes a changed tile only where and when the map draws it, because a fast city
 * changes several tiles for one frame, traffic all the time, and shows only a part of them.
 */
class ChangedTilesTest {
  private val city = City(Random(1))
  private val layer = layerOf(city)

  private fun pixelsAround(shown: MapLayer, place: IntOffset): IntArray =
    rendered(sceneOf(shown, IntOffset((place.x - 1) * TILE, (place.y - 1) * TILE)), EDGE, EDGE)
      .getRGB(0, 0, EDGE, EDGE, null, 0, EDGE)

  private fun layerWithFountainAt(place: IntOffset): MapLayer =
    layerOf(City(Random(1)).also { it.cityMap.setTile(place.x, place.y, FOUNTAIN) })

  @Test
  fun `a changed tile renews no chunk before the map is drawn`() {
    assertThat(layer.chunksChangedBy { layer.tileChanged(1, 1) }).isEqualTo(0)
  }

  @Test
  fun `a changed tile asks for the map to be drawn`() {
    val before = layer.tilesVersion

    layer.tileChanged(1, 1)

    assertThat(layer.tilesVersion).isGreaterThan(before)
  }

  @Test
  fun `drawing the map leaves a changed tile outside the view for later`() {
    layer.tileChanged(FAR.x, FAR.y)

    assertThat(layer.chunksChangedBy { drawn(layer, EDGE, EDGE) }).isEqualTo(0)
  }

  @Test
  fun `several changes of a tile renew its chunk once`() {
    val before = layer.chunks.first().version
    repeat(5) { layer.tileChanged(1, 1) }
    drawn(layer, EDGE, EDGE)

    assertThat(layer.chunks.first().version).isEqualTo(before + 1)
  }

  @Test
  fun `a changed tile that comes into view shows what the city placed`() {
    drawn(layer, EDGE, EDGE)
    city.cityMap.setTile(FAR.x, FAR.y, FOUNTAIN)
    layer.tileChanged(FAR.x, FAR.y)
    drawn(layer, EDGE, EDGE)

    assertThat(pixelsAround(layer, FAR)).isEqualTo(pixelsAround(layerWithFountainAt(FAR), FAR))
  }

  @Test
  fun `a chunk drawn again without a change stays as it is`() {
    layer.tileChanged(1, 1)
    drawn(layer, EDGE, EDGE)

    assertThat(layer.chunksChangedBy { drawn(layer, EDGE, EDGE) }).isEqualTo(0)
  }

  @Test
  fun `a map drawn anew has no changed tile left to draw`() {
    layer.tileChanged(1, 1)
    layer.drawAll()

    assertThat(layer.chunksChangedBy { drawn(layer, EDGE, EDGE) }).isEqualTo(0)
  }

  @Test
  fun `a tile that asked to be drawn again is drawn with the map`() {
    layer.redraw(1, 1)

    assertThat(layer.chunksChangedBy { drawn(layer, EDGE, EDGE) }).isEqualTo(1)
  }

  @Test
  fun `a place outside the map is ignored`() {
    val before = layer.tilesVersion

    layer.redraw(-1, layer.city.tiles().height)

    assertThat(layer.tilesVersion).isEqualTo(before)
  }
}
