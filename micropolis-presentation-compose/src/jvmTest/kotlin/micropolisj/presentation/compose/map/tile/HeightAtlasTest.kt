package micropolisj.presentation.compose.map.tile

import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.toPixelMap
import micropolisj.foundation.map.TileConstants.LHTHR
import micropolisj.foundation.map.TileConstants.NUCLEAR
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.maplook.light.ShapedLight
import micropolisj.presentation.client.maplook.light.TileHeights
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.map.FINE_TILE
import micropolisj.presentation.compose.map.emptyFineSet
import micropolisj.presentation.compose.map.shapeSet
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val RED = 16
private const val BYTE = 0xff

/** The second atlas, which holds the heights of the tiles in the cells of their pictures. */
class HeightAtlasTest {
  private val frames = TileFrames.load()

  init {
    registerGraphics()
  }

  private val heights by lazy { checkNotNull(TileAtlas.ofHeights(frames, TileSheets(shapeSet))) }

  /** The red, which is the height, of the pixel at [x] and [y] of the tile with [number]. */
  private fun heightAt(number: Int, x: Int, y: Int): Int {
    val origin = heights.origin(number)
    val pixel = heights.image.toPixelMap(origin.x + x, origin.y + y, 1, 1).buffer[0]
    return pixel shr RED and BYTE
  }

  @Test
  fun `a set without height pictures has no atlas of heights`() {
    assertThat(TileAtlas.ofHeights(frames, TileSheets(emptyFineSet))).isNull()
  }

  @Test
  fun `the classic set has no atlas of heights`() {
    assertThat(TileAtlas.ofHeights(frames, TileSheets())).isNull()
  }

  @Test
  fun `it is as large as the atlas of the pictures`() {
    assertThat(heights.origin(LHTHR.code + 1).x - heights.origin(LHTHR.code).x).isEqualTo(FINE_TILE)
  }

  @Test
  fun `a tile has the heights of its height picture`() {
    assertThat(heightAt(LHTHR.code, 3, 3)).isEqualTo(10)
  }

  @Test
  fun `a tile is flat where its height picture is black`() {
    assertThat(heightAt(LHTHR.code, 20, 3)).isZero()
  }

  @Test
  fun `a sheet without a height picture has the height of its tile everywhere`() {
    val tile = NUCLEAR.code
    assertThat(heightAt(tile, 20, 3))
      .isEqualTo(ShapedLight.pixelsOf(TileHeights.heightOf(tile), FINE_TILE))
  }

  @Test
  fun `it is unchangeable`() {
    assertThat(heights.image.asSkiaBitmap().isImmutable).isTrue()
  }
}
