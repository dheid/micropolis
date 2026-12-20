package micropolisj.presentation.compose

import androidx.compose.ui.graphics.ImageBitmap
import micropolisj.presentation.client.maplook.GraphicsSet

/**
 * The tile sheets of the graphics [set], each loaded once, by the name the tile recipe gives it.
 */
public class TileSheets(internal val set: GraphicsSet = GraphicsSet.classic()) {
  private val sheets = mutableMapOf<String, ImageBitmap>()

  /** The sheet [name], for example `roads`. */
  public fun sheet(name: String): ImageBitmap =
    sheets.getOrPut(name) { loadGameImage(set, "tiles", "$name.png") }
}
