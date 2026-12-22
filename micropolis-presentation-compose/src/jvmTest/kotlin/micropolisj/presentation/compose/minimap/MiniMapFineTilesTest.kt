package micropolisj.presentation.compose.minimap

import java.util.Random
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.map.QUARTERS
import micropolisj.presentation.compose.map.fineSet
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The small map reads the sheets of a set of 32 pixels, with single and with mixed pixels. */
class MiniMapFineTilesTest {
  private fun tileOf(set: GraphicsSet, isMixed: Boolean, cell: Char): IntArray {
    layerOf(City(Random(7)))
    return MiniMapTileImages(TileFrames.load(), set, isMixed).of(cell.code)
  }

  private fun corners(isMixed: Boolean): List<Int> {
    val pixels = tileOf(fineSet, isMixed, DIRT)
    return listOf(pixels[0], pixels[2], pixels[6], pixels[8])
  }

  @Test
  fun showsTheQuartersOfAFineTileInItsCorners() {
    assertThat(corners(isMixed = false)).isEqualTo(QUARTERS)
  }

  @Test
  fun mixesTheQuartersOfAFineTileFromTheWholeTile() {
    assertThat(corners(isMixed = true)).isEqualTo(QUARTERS)
  }

  @Test
  fun mixesATileTheSetLacksAsBefore() {
    assertThat(tileOf(fineSet, true, ROADS)).isEqualTo(tileOf(GraphicsSet.classic(), true, ROADS))
  }
}
