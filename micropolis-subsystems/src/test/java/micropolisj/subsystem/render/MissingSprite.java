package micropolisj.subsystem.render;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;

/** A train at the top left corner in a frame that has no picture. */
final class MissingSprite implements SpriteView {
  static final int FRAME_WITHOUT_PICTURE = 99;

  @Override
  public SpriteKind getKind() {
    return SpriteKind.TRA;
  }

  @Override
  public int getX() {
    return 0;
  }

  @Override
  public int getY() {
    return 0;
  }

  @Override
  public int getLastX() {
    return 0;
  }

  @Override
  public int getLastY() {
    return 0;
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
    return 16;
  }

  @Override
  public int getHeight() {
    return 16;
  }

  @Override
  public int getFrame() {
    return FRAME_WITHOUT_PICTURE;
  }

  @Override
  public boolean isVisible() {
    return true;
  }
}
