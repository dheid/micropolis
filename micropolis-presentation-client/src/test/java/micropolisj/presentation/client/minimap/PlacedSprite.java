package micropolisj.presentation.client.minimap;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;

/** A sprite of 32 by 32 units whose image is centered on its position, in the units of the map. */
record PlacedSprite(SpriteKind kind, int x, int y, int frame) implements SpriteView {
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
    return x;
  }

  @Override
  public int getLastY() {
    return y;
  }

  @Override
  public int getOffx() {
    return -16;
  }

  @Override
  public int getOffy() {
    return -16;
  }

  @Override
  public int getWidth() {
    return 32;
  }

  @Override
  public int getHeight() {
    return 32;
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
