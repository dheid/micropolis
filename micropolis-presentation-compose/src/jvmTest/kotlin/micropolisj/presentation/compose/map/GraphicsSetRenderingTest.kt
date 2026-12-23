package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import java.util.Random
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileFrames
import micropolisj.foundation.view.SpriteKind
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.map.tile.TileAtlas
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val TEST_SPRITE = 0xFF00FFFF.toInt()

/** The set of the test resources, which holds a terrain sheet and one sprite frame only. */
internal val testSet = GraphicsSet("test-set", 16)

internal const val TEST_TERRAIN = 0xFFFF00FF.toInt()

class GraphicsSetRenderingTest {
  private val frames = TileFrames.load()

  private fun tileOf(set: GraphicsSet, cell: Char): IntArray {
    layerOf(City(Random(7)))
    val atlas = TileAtlas(frames, TileSheets(set), TileTints.none())
    val origin = atlas.origin(frames.tileNumber(cell.code))
    return atlas.image.toPixelMap(origin.x, origin.y, TILE, TILE).buffer
  }

  @Test
  fun drawsATerrainTileFromTheSheetOfTheSet() {
    assertThat(tileOf(testSet, DIRT)).containsOnly(TEST_TERRAIN)
  }

  @Test
  fun drawsATileTheSetLacksFromTheClassicSheet() {
    assertThat(tileOf(testSet, ROADS)).isEqualTo(tileOf(GraphicsSet.classic(), ROADS))
  }

  @Test
  fun takesASpriteFrameFromTheSet() {
    layerOf(City(Random(7)))

    val frame = checkNotNull(SpriteImages(testSet).frame(SpriteKind.TRA, 0))

    assertThat(frame.image.toPixelMap()[0, 0]).isEqualTo(Color(TEST_SPRITE))
  }
}
