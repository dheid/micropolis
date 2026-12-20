package micropolisj.presentation.compose.minimap

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import java.util.Random
import micropolisj.foundation.map.MapState
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.minimap.MiniMapScene
import micropolisj.presentation.compose.map.TEST_TERRAIN
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.map.testSet
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The small map takes its tiles from the graphics set, as the large map does. */
class MiniMapGraphicsSetTest {
  private val frames = TileFrames.load()

  private fun tileOf(set: GraphicsSet, cell: Char): IntArray {
    layerOf(City(Random(7)))
    return MiniMapTileImages(frames, set).of(cell.code)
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
  fun drawsAgainWhenTheSetChanges() {
    var set by mutableStateOf(GraphicsSet.classic())
    val city = goldenMap()
    val size = GOLDEN_WIDTH * MiniMapScene.TILE_SIZE
    val scene =
      ImageComposeScene(width = size, height = GOLDEN_HEIGHT * MiniMapScene.TILE_SIZE) {
        MiniMapPicture(
          city,
          MapState.ALL,
          frame = null,
          modifier = Modifier.fillMaxSize(),
          graphics = set,
        )
      }
    fun drawn(nanos: Long): IntArray =
      scene.render(nanos).toComposeImageBitmap().toPixelMap().buffer
    val before = drawn(0)

    set = testSet
    val after = drawn(1)
    scene.close()

    assertThat(after).isNotEqualTo(before)
  }
}
