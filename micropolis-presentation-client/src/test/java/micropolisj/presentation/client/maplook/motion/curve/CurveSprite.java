package micropolisj.presentation.client.maplook.motion.curve;

import lombok.Getter;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;

/** A sprite that moves as the engine moves one, in sprite units. */
@Getter
final class CurveSprite implements SpriteView {
  private final SpriteKind kind;
  private int lastX;
  private int lastY;
  private int x;
  private int y;
  private int frame;

  CurveSprite(SpriteKind kind, int x, int y, int frame) {
    this.kind = kind;
    lastX = x;
    lastY = y;
    this.x = x;
    this.y = y;
    this.frame = frame;
  }

  /** One step of the simulation by {@code dx} and {@code dy}, then showing {@code newFrame}. */
  CurveSprite step(SpriteMotion motion, int dx, int dy, int newFrame) {
    lastX = x;
    lastY = y;
    x += dx;
    y += dy;
    frame = newFrame;
    motion.moved(this);
    return this;
  }

  /** Several equal steps. */
  CurveSprite steps(SpriteMotion motion, int count, int dx, int dy, int newFrame) {
    for (int i = 0; i < count; i++) {
      step(motion, dx, dy, newFrame);
    }
    return this;
  }

  /** The sprite disappears without another move. */
  void vanish() {
    frame = 0;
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
  public boolean isVisible() {
    return frame != 0;
  }
}
