package micropolisj.presentation.compose

import androidx.compose.ui.graphics.ImageBitmap
import java.util.concurrent.ConcurrentHashMap
import micropolisj.presentation.client.maplook.GraphicsSet

/**
 * The tile sheets of the graphics [set], each loaded once, by the name the tile recipe gives it.
 * Any thread may ask, because the atlases of the light of the day are built in the background.
 */
public class TileSheets(internal val set: GraphicsSet = GraphicsSet.classic()) {
  private val sheets = ConcurrentHashMap<String, ImageBitmap>()

  /** The sheet [name], for example `roads`. */
  public fun sheet(name: String): ImageBitmap =
    sheets.computeIfAbsent(name) { loadGameImage(set, "tiles", "$name.png") }
}
