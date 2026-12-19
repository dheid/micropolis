package micropolisj.presentation.client.map;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;

/** A sprite that stands at the origin, to tell the maps that something moved. */
final class StillSprite implements SpriteView {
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
    return 0;
  }

  @Override
  public int getHeight() {
    return 0;
  }

  @Override
  public int getFrame() {
    return 0;
  }

  @Override
  public boolean isVisible() {
    return true;
  }
}
