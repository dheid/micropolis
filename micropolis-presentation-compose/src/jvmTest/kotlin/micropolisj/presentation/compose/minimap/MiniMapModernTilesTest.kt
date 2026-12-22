package micropolisj.presentation.compose.minimap

import java.util.Random
import micropolisj.foundation.map.TileConstants.WOODS
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.map.layerOf
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** How far the green inside a wood may vary, of 255: the tile itself goes from black to green. */
private const val CALM = 64

/** The modern mode mixes the pixels of a tile on the small map, the classic one samples them. */
class MiniMapModernTilesTest {
  private fun rangeOfGreen(set: GraphicsSet): Int {
    layerOf(City(Random(7)))
    val greens = MiniMapTileImages(TileFrames.load(), set).of(WOODS.code).map { it shr 8 and 0xFF }
    return greens.max() - greens.min()
  }

  @Test
  fun showsAWoodAsACalmAreaInTheModernMode() {
    assertThat(rangeOfGreen(GraphicsSet.modern())).isLessThan(CALM)
  }

  @Test
  fun keepsTheSinglePixelsOfTheOriginalInTheClassicMode() {
    assertThat(rangeOfGreen(GraphicsSet.classic())).isGreaterThan(CALM)
  }
}
