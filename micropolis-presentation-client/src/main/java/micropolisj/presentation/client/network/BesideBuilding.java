package micropolisj.presentation.client.network;

import static micropolisj.foundation.map.TileConstants.getZoneSizeFor;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityDimension;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;

/**
 * The tiles that touch a side of a building, not those at its corners: for a zone of 3 × 3 tiles
 * those of {@code ZonePerimeter}, where its trips start, and the same around a larger building.
 */
final class BesideBuilding implements ZoneAccess {

  @Override
  public List<CityLocation> tilesOf(TileView map, CityLocation center) {
    CityDimension size = getZoneSizeFor(map.getTile(center.getX(), center.getY()));
    // the center of a building is its second column and row
    int left = center.getX() - 1;
    int top = center.getY() - 1;
    List<CityLocation> tiles = new ArrayList<>();
    for (int x = left; x < left + size.width(); x++) {
      addOnMap(tiles, map, x, top - 1);
      addOnMap(tiles, map, x, top + size.height());
    }
    for (int y = top; y < top + size.height(); y++) {
      addOnMap(tiles, map, left - 1, y);
      addOnMap(tiles, map, left + size.width(), y);
    }
    return tiles;
  }

  private static void addOnMap(List<CityLocation> tiles, TileView map, int x, int y) {
    if (map.testBounds(x, y)) {
      tiles.add(new CityLocation(x, y));
    }
  }
}
