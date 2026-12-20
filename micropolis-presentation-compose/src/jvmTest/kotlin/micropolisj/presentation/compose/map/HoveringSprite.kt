package micropolisj.presentation.compose.map

import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView

/** A visible sprite of [width] pixels centered at [POSITION], showing [shown]. */
internal class HoveringSprite(
  private val kind: SpriteKind,
  private val shown: Int,
  private val width: Int,
) : SpriteView {
  override fun getKind(): SpriteKind = kind

  override fun getX(): Int = POSITION

  override fun getY(): Int = POSITION

  override fun getLastX(): Int = POSITION

  override fun getLastY(): Int = POSITION

  override fun getOffx(): Int = -width / 2

  override fun getOffy(): Int = -width / 2

  override fun getWidth(): Int = width

  override fun getHeight(): Int = width

  override fun getFrame(): Int = shown

  override fun isVisible(): Boolean = true

  companion object {
    const val POSITION = 80
  }
}
