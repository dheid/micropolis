package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.ImageBitmap
import micropolisj.foundation.view.SpriteKind
import micropolisj.presentation.client.maplook.GraphicsSet
import micropolisj.presentation.compose.findGameImage

/** The pictures of the sprites of the graphics [set], each frame loaded once when first drawn. */
internal class SpriteImages(private val set: GraphicsSet = GraphicsSet.classic()) {
  private val frames = mutableMapOf<Pair<SpriteKind, Int>, ImageBitmap?>()

  /** The picture of the [frame] of [kind], counted from 0, or none if the game has none. */
  fun frame(kind: SpriteKind, frame: Int): ImageBitmap? =
    frames.getOrPut(kind to frame) {
      findGameImage(set, "sprites", "obj${kind.objectId}-$frame.png")
    }
}
