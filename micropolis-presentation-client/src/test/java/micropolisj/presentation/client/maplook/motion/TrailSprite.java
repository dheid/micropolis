package micropolisj.presentation.client.maplook.motion;

import lombok.AllArgsConstructor;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;

/** A sprite of a kind that moved from one position to another, in sprite units. */
@AllArgsConstructor
final class TrailSprite implements SpriteView {
  private final SpriteKind kind;
  private final int lastX;
  private final int lastY;
  private final int x;
  private final int y;
  private final int frame;

  /** A ship that moved along a row. */
  static TrailSprite ship(int lastX, int x) {
    return new TrailSprite(SpriteKind.SHI, lastX, 80, x, 80, 1);
  }

  /** An airplane in flight that moved along a row. */
  static TrailSprite airplane(int lastX, int x) {
    return new TrailSprite(SpriteKind.AIR, lastX, 80, x, 80, 1);
  }

  /** A helicopter that stands still. */
  static TrailSprite helicopter(int x, int y) {
    return new TrailSprite(SpriteKind.COP, x, y, x, y, 1);
  }

  @Override
  public SpriteKind getKind() {
    return kind;
  }

  @Override
  public int getX() {
    return x;
  }

  @Override
  public int getY() {
    return y;
  }

  @Override
  public int getLastX() {
    return lastX;
  }

  @Override
  public int getLastY() {
    return lastY;
  }

  @Override
  public int getOffx() {
    return 0;
  }

  @Override
  public int getOffy() {
    return 0;
  }

  @Override
  public int getWidth() {
    return 0;
  }

  @Override
  public int getHeight() {
    return 0;
  }

  @Override
  public int getFrame() {
    return frame;
  }

  @Override
  public boolean isVisible() {
    return frame != 0;
  }
}
