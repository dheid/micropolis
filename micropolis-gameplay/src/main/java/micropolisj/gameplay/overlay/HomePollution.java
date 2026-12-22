package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.isZoneCenter;
import static micropolisj.foundation.map.TileConstants.residentialZonePop;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.Zones;

/** How polluted the air is where the citizens live. */
@RequiredArgsConstructor
final class HomePollution {
  private final CityMap map;
  private final Zones zones;

  /**
   * The pollution at the centers of the residential zones, each weighted by its residents; 0 if
   * nobody lives in the city.
   */
  int average(OverlayView pollution) {
    int total = 0;
    int people = 0;
    for (int x = 0; x < map.getWidth(); x++) {
      for (int y = 0; y < map.getHeight(); y++) {
        char tile = map.getTile(x, y);
        if (tile < COMBASE && isZoneCenter(tile)) {
          int residents = residents(zones, x, y, tile);
          total += residents * pollution.valueAt(x, y);
          people += residents;
        }
      }
    }
    return people == 0 ? 0 : total / people;
  }

  /** The residents of the residential zone centered here, whose tile is given. */
  static int residents(Zones zones, int x, int y, char tile) {
    return tile == RESCLR ? zones.countHouses(x, y) : residentialZonePop(tile);
  }
}
