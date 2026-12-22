package micropolisj.presentation.compose.map

import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView

/**
 * An airplane, or a sprite of another [kind], that moves from [from] to [to] sprite units along a
 * row, counting how often it is drawn.
 */
internal class GlidingSprite(
  var from: Int,
  var to: Int,
  private val kind: SpriteKind = SpriteKind.AIR,
) : SpriteView {
  var timesDrawn = 0
    private set

  override fun getKind(): SpriteKind = kind

  override fun getX(): Int = to

  override fun getY(): Int = ROW

  override fun getLastX(): Int = from

  override fun getLastY(): Int = ROW

  override fun getOffx(): Int = 0

  override fun getOffy(): Int = 0

  override fun getWidth(): Int = 0

  override fun getHeight(): Int = 0

  override fun getFrame(): Int = 1

  override fun isVisible(): Boolean = true.also { timesDrawn++ }

  companion object {
    private const val ROW = 80
  }
}
