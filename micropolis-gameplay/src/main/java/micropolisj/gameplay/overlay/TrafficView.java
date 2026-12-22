package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.isRoad;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.view.OverlayView;

/**
 * The traffic of the city as the player sees it. A section of the traffic map holds two by two
 * tiles, so a road and a rail beside it share one: a road shows its own cars only, everything else,
 * a crossing of both too, the busier of the two.
 */
@RequiredArgsConstructor
final class TrafficView implements OverlayView {

  private final TileView map;
  private final OverlayGrid roads;
  private final OverlayGrid rails;

  @Override
  public int getCellSize() {
    return roads.getCellSize();
  }

  @Override
  public int getColumns() {
    return roads.getColumns();
  }

  @Override
  public int getRows() {
    return roads.getRows();
  }

  @Override
  public int cellAt(int column, int row) {
    return Math.max(roads.cellAt(column, row), rails.cellAt(column, row));
  }

  @Override
  public int valueAt(int xpos, int ypos) {
    int cars = roads.valueAt(xpos, ypos);
    return isRoad(map.getTile(xpos, ypos)) ? cars : Math.max(cars, rails.valueAt(xpos, ypos));
  }
}
