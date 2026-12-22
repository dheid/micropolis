package micropolisj.presentation.client.maplook;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;

/**
 * The line the map draws for the route of the trips of a queried zone: the corner points of a line
 * through the centers of the tiles of the route, with straight runs merged into one segment, and
 * the direction of the arrow head at its end.
 *
 * @param corners the tiles where the line starts, turns and ends; the line passes through their
 *     centers
 * @param arrowDx the horizontal direction of the last segment, -1, 0 or 1
 * @param arrowDy its vertical direction, -1, 0 or 1
 */
public record RouteLine(List<CityLocation> corners, int arrowDx, int arrowDy) {

  public RouteLine {
    corners = List.copyOf(corners);
  }

  /**
   * The line through the {@code route} tiles in order; it has no points where the route is empty.
   */
  public static RouteLine through(List<CityLocation> route) {
    List<CityLocation> corners = new ArrayList<>();
    int dx = 0;
    int dy = 0;
    for (CityLocation tile : route) {
      if (corners.isEmpty()) {
        corners.add(tile);
        continue;
      }
      CityLocation last = corners.get(corners.size() - 1);
      int stepX = Integer.signum(tile.getX() - last.getX());
      int stepY = Integer.signum(tile.getY() - last.getY());
      if (stepX == 0 && stepY == 0) {
        continue;
      }
      boolean continues = corners.size() > 1 && stepX == dx && stepY == dy;
      if (continues) {
        corners.set(corners.size() - 1, tile);
      } else {
        corners.add(tile);
      }
      dx = stepX;
      dy = stepY;
    }
    return new RouteLine(corners, dx, dy);
  }

  /** Whether the line has a direction at its end, which needs at least two tiles. */
  public boolean hasArrow() {
    return arrowDx != 0 || arrowDy != 0;
  }
}
