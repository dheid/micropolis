package micropolisj.presentation.compose.map.tile

import androidx.compose.ui.graphics.toPixelMap
import micropolisj.foundation.map.TileConstants
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.map.TILE
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** With cars on the map the atlas shows the roads with traffic as plain roads. */
class CarlessAtlasTest {
  private val frames = TileFrames.load()

  private fun pictureOf(atlas: TileAtlas, cell: Int): List<Int> {
    val origin = atlas.origin(frames.tileNumber(cell))
    val pixels = atlas.image.toPixelMap(origin.x, origin.y, TILE, TILE)
    return pixels.buffer.toList()
  }

  private fun atlas(withoutCars: Boolean): TileAtlas {
    registerGraphics()
    return TileAtlas(frames, TileSheets(), TileTints.none(), withoutCars)
  }

  @Test
  fun `shows a road with heavy traffic as a plain road`() {
    val atlas = atlas(withoutCars = true)

    assertThat(pictureOf(atlas, TileConstants.HTRFBASE.code + 2))
      .isEqualTo(pictureOf(atlas, TileConstants.ROADS.code))
  }

  @Test
  fun `shows a wide road with heavy traffic as a plain wide road`() {
    val atlas = atlas(withoutCars = true)

    assertThat(pictureOf(atlas, TileConstants.WIDE_HEAVY_TRAFFIC.code))
      .isEqualTo(pictureOf(atlas, TileConstants.WIDE_ROADS.code))
  }

  @Test
  fun `paints cars on a wide road otherwise`() {
    val atlas = atlas(withoutCars = false)

    assertThat(pictureOf(atlas, TileConstants.WIDE_HEAVY_TRAFFIC.code))
      .isNotEqualTo(pictureOf(atlas, TileConstants.WIDE_ROADS.code))
  }

  @Test
  fun `keeps the classic cars otherwise`() {
    val atlas = atlas(withoutCars = false)

    assertThat(pictureOf(atlas, TileConstants.HTRFBASE.code + 2))
      .isNotEqualTo(pictureOf(atlas, TileConstants.ROADS.code))
  }
}
