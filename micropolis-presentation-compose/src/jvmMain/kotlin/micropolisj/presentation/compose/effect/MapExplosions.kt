package micropolisj.presentation.compose.effect

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntOffset
import java.util.Collections
import java.util.WeakHashMap
import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView

/**
 * The image up to which an explosion counts as new: it may move on to its second one before it
 * reports its first move.
 */
private const val LAST_NEW_FRAME = 2

/** The explosions that the sprites of a map report, each of them once. */
internal class MapExplosions {
  // weak, so that a sprite that is gone can be collected
  private val noted = Collections.newSetFromMap(WeakHashMap<SpriteView, Boolean>())

  /** Where the last explosion is, in sprite units, which are the pixels of the tile pictures. */
  var last: IntOffset = IntOffset.Zero
    private set

  /** Counts the explosions. */
  var version: Int by mutableIntStateOf(0)
    private set

  fun moved(sprite: SpriteView) {
    if (
      sprite.kind == SpriteKind.EXP &&
        sprite.isVisible &&
        sprite.frame <= LAST_NEW_FRAME &&
        noted.add(sprite)
    ) {
      last = IntOffset(sprite.x, sprite.y)
      version++
    }
  }
}
