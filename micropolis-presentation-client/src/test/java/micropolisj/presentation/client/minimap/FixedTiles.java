package micropolisj.presentation.client.minimap;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileView;

/** A map of 6 by 4 tiles that are all the same. */
@RequiredArgsConstructor
final class FixedTiles implements TileView {
  private final char tile;
  private final boolean powered;

  @Override
  public int getWidth() {
    return 6;
  }

  @Override
  public int getHeight() {
    return 4;
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return tile;
  }

  @Override
  public boolean isTilePowered(int xpos, int ypos) {
    return powered;
  }

  @Override
  public boolean testBounds(int xpos, int ypos) {
    return xpos >= 0 && ypos >= 0 && xpos < getWidth() && ypos < getHeight();
  }
}
