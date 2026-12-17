package micropolisj.presentation.compose

import androidx.compose.ui.graphics.ImageBitmap

/** The tile sheets of the game, each loaded once, by the name the tile recipe gives it. */
public class TileSheets {
  private val sheets = mutableMapOf<String, ImageBitmap>()

  /** The sheet [name], for example `roads`, from `/game-images/tiles/`. */
  public fun sheet(name: String): ImageBitmap =
    sheets.getOrPut(name) { loadGameImage("/game-images/tiles/$name.png") }
}
