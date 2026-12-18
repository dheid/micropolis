package micropolisj.presentation.compose.minimap

import java.awt.Image
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import javax.swing.ImageIcon
import micropolisj.foundation.map.TileFrames
import micropolisj.presentation.client.minimap.MiniMapScene

private const val TILE = MiniMapScene.TILE_SIZE
private const val SHEET_TILE = 16

/**
 * The tiles at the size of the small map, each made once, as the Swing renderer made them: the
 * layers of a tile are scaled to three pixels with Java2D's nearest neighbor sampling and drawn one
 * over the other. Skia's nearest neighbor sampling picks other pixels of the sheet at this size, so
 * the pictures would differ from the classic map.
 */
internal class MiniMapTileImages(private val frames: TileFrames) {
  private val images = arrayOfNulls<IntArray>(frames.tileCount)
  private val sheets = mutableMapOf<String, Image>()

  /** The pixels of the tile with the number [tile], row by row, as ARGB. */
  fun of(tile: Int): IntArray {
    val number = frames.tileNumber(tile)
    return images[number] ?: make(tile).also { images[number] = it }
  }

  private fun make(tile: Int): IntArray {
    // ARGB keeps the transparency of the layers, like the images of the Swing renderer
    val image = BufferedImage(TILE, TILE, BufferedImage.TYPE_INT_ARGB)
    val graphics = image.createGraphics()
    graphics.setRenderingHint(
      RenderingHints.KEY_INTERPOLATION,
      RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR,
    )
    for (layer in frames.layersOf(tile)) {
      graphics.drawImage(
        sheet(layer.image()),
        0,
        0,
        TILE,
        TILE,
        layer.offsetX(),
        layer.offsetY(),
        layer.offsetX() + SHEET_TILE,
        layer.offsetY() + SHEET_TILE,
        null,
      )
    }
    graphics.dispose()
    return image.getRGB(0, 0, TILE, TILE, null, 0, TILE)
  }

  // loaded as the Swing renderer loads them: the loading decides which pixels Java2D samples
  private fun sheet(name: String): Image =
    sheets.getOrPut(name) {
      val resource = "/game-images/tiles/$name.png"
      ImageIcon(checkNotNull(MiniMapTileImages::class.java.getResource(resource)) { resource })
        .image
    }
}
