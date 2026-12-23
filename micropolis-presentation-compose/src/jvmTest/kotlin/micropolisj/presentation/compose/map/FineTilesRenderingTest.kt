package micropolisj.presentation.compose.map

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import java.awt.image.BufferedImage
import java.util.Random
import micropolisj.foundation.map.TileConstants.DIRT
import micropolisj.foundation.map.TileConstants.RIVER
import micropolisj.foundation.map.TileConstants.ROADS
import micropolisj.foundation.map.TileFrames
import micropolisj.gameplay.City
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.client.maplook.TileTint
import micropolisj.presentation.client.maplook.TileTints
import micropolisj.presentation.compose.TileSheets
import micropolisj.presentation.compose.map.tile.TileAtlas
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

private const val VIEW = 400
private const val DISPLAY_SCALE = 1.25f

/** The map draws the tiles of a set of 32 pixels sharp, from its chunks. */
class FineTilesRenderingTest {
  private val city = City(Random(7)).also { it.cityMap.setTile(1, 0, ROADS) }

  private fun layer(set: GraphicsSet, tint: TileTint = TileTints.none()): MapLayer =
    layerOf(city, tint, sheets = TileSheets(set))

  private fun drawn(layer: MapLayer, tile: Int): BufferedImage =
    rendered(sceneOf(layer, tileSize = tile, sprites = emptyArray()), VIEW, VIEW)

  private fun atlasTile(set: GraphicsSet, tint: TileTint, cell: Char): IntArray {
    val atlas = layer(set, tint).atlas
    val edge = atlas.image.width / TileAtlas.COLUMNS
    val origin = atlas.origin(TileFrames.load().tileNumber(cell.code))
    return atlas.image.toPixelMap(origin.x, origin.y, edge, edge).buffer
  }

  @Test
  fun `a tile of the set shows each of its pixels`() {
    assertThat(drawn(layer(fineSet), FINE_TILE).square(0, 0, FINE_TILE))
      .isEqualTo(quarters(FINE_TILE))
  }

  @Test
  fun `a tile the set lacks shows each classic pixel as two by two`() {
    val classic = drawn(layer(GraphicsSet.classic()), TILE).square(TILE, 0, TILE)

    assertThat(drawn(layer(fineSet), FINE_TILE).square(FINE_TILE, 0, FINE_TILE))
      .isEqualTo(classic.doubled(TILE))
  }

  @Test
  fun `a tile keeps its quarters at half its size`() {
    assertThat(drawn(layer(fineSet), TILE).square(0, 0, TILE)).isEqualTo(quarters(TILE))
  }

  @Test
  fun `a tile shows its pixels again after the map was zoomed out`() {
    val layer = layer(fineSet)
    drawn(layer, 8)

    assertThat(drawn(layer, FINE_TILE).square(0, 0, FINE_TILE)).isEqualTo(quarters(FINE_TILE))
  }

  @Test
  fun `a tile changed while the map was zoomed out shows its new picture`() {
    val layer = layer(fineSet)
    drawn(layer, 8)
    city.cityMap.setTile(1, 0, DIRT)
    layer.tileChanged(1, 0)

    assertThat(drawn(layer, FINE_TILE).square(FINE_TILE, 0, FINE_TILE))
      .isEqualTo(quarters(FINE_TILE))
  }

  @Test
  fun `an earthquake moves the rows of the fine tiles`() {
    val scene =
      sceneOf(
        layer(fineSet),
        tileSize = FINE_TILE,
        sprites = emptyArray(),
        rowOffset = { if (it == 1) 3 else 0 },
      )

    assertThat(rendered(scene, VIEW, VIEW).square(3, FINE_TILE, FINE_TILE))
      .isEqualTo(quarters(FINE_TILE))
  }

  @Test
  fun `a tint recolors every pixel of a fine tile`() {
    assertThat(atlasTile(fineSet, riverTint, RIVER))
      .hasSize(FINE_TILE * FINE_TILE)
      .containsOnly(TINT_GREEN)
  }

  @Test
  fun `a tint leaves the other fine tiles as they are`() {
    assertThat(atlasTile(fineSet, riverTint, DIRT)).isEqualTo(quarters(FINE_TILE))
  }

  private fun inChunks(layer: MapLayer, scaling: MapScaling): IntArray =
    rendered(
        sceneOf(layer, BORDER, FINE_TILE, scaling, sprites = emptyArray()),
        VIEW,
        VIEW,
        DISPLAY_SCALE,
      )
      .square(0, 0, VIEW)

  // the same part of the map, drawn from the whole picture instead of from the chunks
  private fun asOnePicture(layer: MapLayer, scaling: MapScaling): IntArray {
    inChunks(layer, scaling)
    layer.drawEveryChunk()
    val size = city.cityMap.width * FINE_TILE
    val height = city.cityMap.height * FINE_TILE
    return picture(VIEW, VIEW) {
        scale(DISPLAY_SCALE, pivot = Offset.Zero) {
          translate(-BORDER.x.toFloat(), -BORDER.y.toFloat()) {
            drawPixels(layer.image, scaling, dstSize = IntSize(size, height))
          }
        }
      }
      .square(0, 0, VIEW)
  }

  @Test
  fun `the chunks of fine tiles leave no seam`() {
    val layer = layer(fineSet)

    assertThat(inChunks(layer, MapScaling.PIXELATED))
      .isEqualTo(asOnePicture(layer, MapScaling.PIXELATED))
  }

  @Test
  fun `the chunks of fine tiles leave no seam with smooth scaling`() {
    val layer = layer(fineSet)

    assertThat(inChunks(layer, MapScaling.SMOOTH)).isEqualTo(asOnePicture(layer, MapScaling.SMOOTH))
  }

  private companion object {
    // the border of the chunks at tile 16 lies in the view, inside a pixel of the screen
    val BORDER = IntOffset(12 * FINE_TILE + 1, 12 * FINE_TILE + 1)
  }
}
