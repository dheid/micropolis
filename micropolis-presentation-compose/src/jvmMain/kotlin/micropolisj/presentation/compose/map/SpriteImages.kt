package micropolisj.presentation.compose.map

import androidx.compose.ui.graphics.ImageBitmap
import micropolisj.foundation.view.SpriteKind
import micropolisj.presentation.compose.loadGameImage

/** The pictures of the sprites, each frame loaded once when it is first drawn. */
internal class SpriteImages {
  private val frames = mutableMapOf<Pair<SpriteKind, Int>, ImageBitmap?>()

  /** The picture of the [frame] of [kind], counted from 0, or none if the game has none. */
  fun frame(kind: SpriteKind, frame: Int): ImageBitmap? =
    frames.getOrPut(kind to frame) {
      val resource = "/game-images/sprites/obj${kind.objectId}-$frame.png"
      if (SpriteImages::class.java.getResource(resource) == null) null else loadGameImage(resource)
    }
}
