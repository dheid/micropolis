package micropolisj.gameplay.view;

import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;

/** The zones without power. */
public final class UnpoweredZones {

  private UnpoweredZones() {}

  /** The centers of the zones without power, row by row. */
  public static List<CityLocation> centers(TileView tiles) {
    List<CityLocation> dark = new ArrayList<>();
    for (int y = 0; y < tiles.getHeight(); y++) {
      for (int x = 0; x < tiles.getWidth(); x++) {
        if (isZoneCenter(tiles.getTile(x, y)) && !tiles.isTilePowered(x, y)) {
          dark.add(new CityLocation(x, y));
        }
      }
    }
    return Collections.unmodifiableList(dark);
  }
}
