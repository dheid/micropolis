package micropolisj.presentation.compose.map

import micropolisj.foundation.view.SpriteKind
import micropolisj.foundation.view.SpriteView

private const val START_X = 16
private const val START_Y = 32
private const val EAST = 3

/** An airplane that moves as the engine moves one, a [step] at a time. */
internal class TurningSprite : SpriteView {
  private var fromX = START_X
  private var fromY = START_Y
  private var toX = START_X
  private var toY = START_Y
  private var shown = EAST

  /** One step of the simulation by [dx] and [dy], then showing [frame]. */
  fun step(dx: Int, dy: Int, frame: Int) {
    fromX = toX
    fromY = toY
    toX += dx
    toY += dy
    shown = frame
  }

  override fun getKind(): SpriteKind = SpriteKind.AIR

  override fun getX(): Int = toX

  override fun getY(): Int = toY

  override fun getLastX(): Int = fromX

  override fun getLastY(): Int = fromY

  override fun getOffx(): Int = 0

  override fun getOffy(): Int = 0

  override fun getWidth(): Int = 0

  override fun getHeight(): Int = 0

  override fun getFrame(): Int = shown

  override fun isVisible(): Boolean = true
}
