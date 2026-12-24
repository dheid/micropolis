package micropolisj.presentation.client.ambience;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;

/** A sprite that stands in the upper left corner of a tile. */
@RequiredArgsConstructor
final class StagedSprite implements SpriteView {
  private final SpriteKind kind;
  private final int column;
  private final int row;
  private final int frame;

  StagedSprite(SpriteKind kind, int column, int row) {
    this(kind, column, row, 1);
  }

  @Override
  public SpriteKind getKind() {
    return kind;
  }

  @Override
  public int getX() {
    return 16 * column;
  }

  @Override
  public int getY() {
    return 16 * row;
  }

  @Override
  public int getLastX() {
    return getX();
  }

  @Override
  public int getLastY() {
    return getY();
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
    return frame;
  }

  @Override
  public boolean isVisible() {
    return frame > 0;
  }
}
