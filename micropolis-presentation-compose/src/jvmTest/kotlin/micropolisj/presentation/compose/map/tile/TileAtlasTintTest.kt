package micropolisj.presentation.compose.map.tile

import androidx.compose.ui.graphics.toPixelMap
import java.util.Random
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.map.TINT_GREEN
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.riverTint
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class TileAtlasTintTest {
  private val frames = TileFrames.load()

  private fun tileOf(tint: TileTint, cell: Char): IntArray {
    layerOf(City(Random(7)))
    val atlas = TileAtlas(frames, TileSheets(), tint)
    val origin = atlas.origin(frames.tileNumber(cell.code))
    return atlas.image.toPixelMap(origin.x, origin.y, TILE, TILE).buffer
  }

  @Test
  fun paintsEveryPixelOfTheRiverTile() {
    assertThat(tileOf(riverTint, RIVER)).containsOnly(TINT_GREEN)
  }

  @Test
  fun leavesTheDirtTileAsItIs() {
    assertThat(tileOf(riverTint, DIRT)).isEqualTo(tileOf(TileTints.none(), DIRT))
  }
}
