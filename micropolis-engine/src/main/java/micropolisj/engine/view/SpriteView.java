package micropolisj.engine.view;

import micropolisj.engine.SpriteKind;

/** A moving object on the map, to draw only. */
public interface SpriteView {

  SpriteKind getKind();

  /** The position in sprite units, sixteen to a tile. */
  int getX();

  int getY();

  /** The position before the last move. */
  int getLastX();

  int getLastY();

  /** Where the image starts, relative to the position. */
  int getOffx();

  int getOffy();

  int getWidth();

  int getHeight();

  /** The image of the animation, 0 while the sprite is gone. */
  int getFrame();

  boolean isVisible();
}
