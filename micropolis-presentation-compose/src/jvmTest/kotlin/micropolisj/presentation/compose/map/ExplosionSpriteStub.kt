package micropolisj.presentation.compose.map

import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView

/** An explosion centered at [x] and [y] in sprite units, showing its image [shown]. */
internal class ExplosionSpriteStub(
  private val x: Int,
  private val y: Int,
  private val shown: Int = 1,
) : SpriteView {
  override fun getKind(): SpriteKind = SpriteKind.EXP

  override fun getX(): Int = x

  override fun getY(): Int = y

  override fun getLastX(): Int = x

  override fun getLastY(): Int = y

  override fun getOffx(): Int = 0

  override fun getOffy(): Int = 0

  override fun getWidth(): Int = 0

  override fun getHeight(): Int = 0

  override fun getFrame(): Int = shown

  override fun isVisible(): Boolean = shown != 0
}
