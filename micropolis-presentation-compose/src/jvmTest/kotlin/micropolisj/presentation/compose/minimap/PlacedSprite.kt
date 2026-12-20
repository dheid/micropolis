package micropolisj.presentation.compose.minimap

import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView

/** A visible sprite whose image is centered on its position, in the units of the map. */
internal class PlacedSprite(private val kind: SpriteKind, var column: Int, private val row: Int) :
  SpriteView {
  override fun getKind(): SpriteKind = kind

  override fun getX(): Int = column

  override fun getY(): Int = row

  override fun getLastX(): Int = column

  override fun getLastY(): Int = row

  override fun getOffx(): Int = -16

  override fun getOffy(): Int = -16

  override fun getWidth(): Int = 32

  override fun getHeight(): Int = 32

  override fun getFrame(): Int = 1

  override fun isVisible(): Boolean = true
}
