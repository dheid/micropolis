package micropolisj.presentation.compose.map

import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView

/** A sprite of [kind] that moved from [from] to [to] sprite units along a row. */
internal class DisasterSprite(
  private val kind: SpriteKind,
  private val from: Int,
  private val to: Int,
) : SpriteView {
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

  override fun isVisible(): Boolean = true

  companion object {
    private const val ROW = 80
  }
}
