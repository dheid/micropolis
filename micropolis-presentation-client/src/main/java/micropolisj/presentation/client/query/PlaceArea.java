package micropolisj.presentation.client.query;

import static micropolisj.foundation.map.TileConstants.getZoneSizeFor;

import micropolisj.foundation.map.BuildingCenters;
import micropolisj.foundation.map.CityDimension;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;

/**
 * The tiles that a picture of a queried place shows: the whole building, or the place with its
 * neighbors where there is none.
 *
 * @param x the leftmost column
 * @param y the topmost row
 * @param columns the number of columns
 * @param rows the number of rows
 */
public record PlaceArea(int x, int y, int columns, int rows) {

  /** A place without a building is shown as large as a zone. */
  private static final int NEIGHBORHOOD = 3;

  /** The area to show for the tile in column {@code x} and row {@code y} of {@code map}. */
  public static PlaceArea around(TileView map, int x, int y) {
    return new BuildingCenters(map)
        .centerOf(x, y)
        .map(center -> building(map, center))
        .orElseGet(() -> neighborhood(map, x, y));
  }

  private static PlaceArea building(TileView map, CityLocation center) {
    CityDimension size = getZoneSizeFor(map.getTile(center.getX(), center.getY()));
    // the center of a building is its second column and row
    return new PlaceArea(center.getX() - 1, center.getY() - 1, size.width(), size.height());
  }

  private static PlaceArea neighborhood(TileView map, int x, int y) {
    return new PlaceArea(
        Math.clamp(x - 1, 0, map.getWidth() - NEIGHBORHOOD),
        Math.clamp(y - 1, 0, map.getHeight() - NEIGHBORHOOD),
        NEIGHBORHOOD,
        NEIGHBORHOOD);
  }
}
