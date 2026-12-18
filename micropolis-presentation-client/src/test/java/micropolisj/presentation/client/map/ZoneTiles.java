package micropolisj.presentation.client.map;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.map.TileView;

/** A map of residential zone centers, powered or not. */
@RequiredArgsConstructor
final class ZoneTiles implements TileView {
  private final boolean powered;

  @Override
  public int getWidth() {
    return 4;
  }

  @Override
  public int getHeight() {
    return 4;
  }

  @Override
  public char getTile(int xpos, int ypos) {
    return TileConstants.RESCLR;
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
