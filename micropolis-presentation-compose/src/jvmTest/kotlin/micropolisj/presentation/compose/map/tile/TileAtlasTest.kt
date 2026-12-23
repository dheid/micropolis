package micropolisj.presentation.compose.map.tile

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import java.util.Random
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.presentation.client.map.AnimatedTiles
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.drawTile
import micropolisj.presentation.compose.drawTiles
import micropolisj.presentation.compose.map.drawEveryChunk
import micropolisj.presentation.compose.map.layerOf
import micropolisj.presentation.compose.registerGraphics
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class TileAtlasTest {
  private val frames = TileFrames.load()
  private val sheets = TileSheets()

  private fun atlas(): TileAtlas {
    registerGraphics()
    return TileAtlas(frames, sheets, TileTints.none())
  }

  private fun pictureOf(width: Int, height: Int, draw: DrawScope.() -> Unit): IntArray {
    val image = ImageBitmap(width, height)
    CanvasDrawScope()
      .draw(
        Density(1f),
        LayoutDirection.Ltr,
        Canvas(image),
        Size(width.toFloat(), height.toFloat()),
        draw,
      )
    return image.toPixelMap().buffer
  }

  @Test
  fun layerShowsEveryTileAsItsLayersDrawIt() {
    val city = City(Random(7))
    val layer = layerOf(city)
    val expected =
      pictureOf(layer.image.width, layer.image.height) {
        drawTiles(
          AnimatedTiles(city.mapSource.tiles()),
          frames,
          sheets,
          16,
          0 until layer.image.width / 16,
          0 until layer.image.height / 16,
        )
      }
    layer.drawEveryChunk()

    assertThat(layer.image.toPixelMap().buffer).isEqualTo(expected)
  }

  @Test
  fun placesTileNumberInItsColumnAndRow() {
    assertThat(atlas().origin(33)).isEqualTo(IntOffset(16, 16))
  }

  @Test
  fun placesANumberWithoutATileAtDirt() {
    assertThat(atlas().origin(4000)).isEqualTo(IntOffset(0, 0))
  }

  @Test
  fun isThirtyTwoTilesWide() {
    assertThat(atlas().image.width).isEqualTo(512)
  }

  @Test
  fun isHighEnoughForEveryTile() {
    assertThat(atlas().image.height).isEqualTo((frames.tileCount + 31) / 32 * 16)
  }

  @Test
  fun holdsTileZeroAsItsLayersDrawIt() {
    val expected = pictureOf(16, 16) { drawTile(0, frames, sheets, 16, 0, 0) }
    assertThat(atlas().image.toPixelMap(0, 0, 16, 16).buffer).isEqualTo(expected)
  }

  @Test
  fun isUnchangeable() {
    assertThat(atlas().image.asSkiaBitmap().isImmutable).isTrue()
  }
}
