package micropolisj.gameplay.route;

import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import com.google.common.collect.ImmutableList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.gameplay.CitySettings;

/**
 * The powered residential, commercial and industrial zones that no road touches and no train
 * station serves. A zone without power is left out, because it already shows the sign for that. It
 * only reads the map and draws no random number.
 */
public final class RoadlessZones {

  private final TileView map;
  private final TripRoads roads;

  public RoadlessZones(TileView map, CitySettings settings) {
    this.map = map;
    roads = TripRoads.forCity(map, settings);
  }

  /** The centers of the zones, row by row. */
  public List<CityLocation> find() {
    ImmutableList.Builder<CityLocation> found = ImmutableList.builder();
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        addIfWithoutRoad(found, x, y);
      }
    }
    return found.build();
  }

  private void addIfWithoutRoad(ImmutableList.Builder<CityLocation> found, int x, int y) {
    if (isWithoutRoad(x, y)) {
      found.add(new CityLocation(x, y));
    }
  }

  private boolean isWithoutRoad(int x, int y) {
    char tile = map.getTile(x, y);
    return isZoneCenter(tile)
        && TripSource.sourceOf(tile).isPresent()
        && map.isTilePowered(x, y)
        && !roads.isServed(x, y);
  }
}
