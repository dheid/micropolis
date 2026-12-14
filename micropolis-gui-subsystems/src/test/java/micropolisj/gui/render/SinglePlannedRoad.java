package micropolisj.gui.render;

import static micropolisj.engine.map.TileConstants.CLEAR;
import static micropolisj.engine.map.TileConstants.ROADS;

import lombok.RequiredArgsConstructor;
import micropolisj.engine.map.CityRect;
import micropolisj.engine.map.PlannedTilesView;

/** A plan of one road tile. */
@RequiredArgsConstructor
final class SinglePlannedRoad implements PlannedTilesView {
  private final int roadX;
  private final int roadY;

  @Override
  public int getTile(int x, int y) {
    return x == roadX && y == roadY ? ROADS : CLEAR;
  }

  @Override
  public CityRect getBounds() {
    return new CityRect(roadX, roadY, 1, 1);
  }
}
