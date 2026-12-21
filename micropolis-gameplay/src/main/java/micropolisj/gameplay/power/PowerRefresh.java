package micropolisj.gameplay.power;

import static micropolisj.foundation.map.TileConstants.isZoneCenter;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.MapEvents;
import micropolisj.gameplay.PowerGrid;
import micropolisj.gameplay.Zones;

/**
 * Distributes the power again at once after an action of the player and gives every zone the power
 * bit the new result says, instead of waiting for the scans of the next two weeks (rule {@code
 * POWER_FLOWS_AT_ONCE}).
 *
 * <p>It leaves the work of the weekly scans alone: it finds the plants on the map itself, so the
 * census and the list of plants that the map scan fills stay as they are, and it reports no
 * brownout, which the weekly scan does. It draws no random number, so the result depends only on
 * the map.
 */
public final class PowerRefresh {
  private final CityMap map;
  private final PowerGrid grid;
  private final Zones zones;
  private final MapEvents events;

  /** The plants found on the map, which the distribution takes out one by one. */
  private final List<CityLocation> plants = new ArrayList<>();

  /**
   * The marks that list plants for the map scan, which the distribution clears for every plant it
   * takes. This list is made anew for each scan and needs none, so nothing is ever marked.
   */
  private final boolean[][] unmarked;

  public PowerRefresh(CityParts parts) {
    map = parts.getMap();
    grid = parts.getPowerGrid();
    zones = parts.getZones();
    events = parts.getMapEvents();
    unmarked = new boolean[map.getHeight()][map.getWidth()];
  }

  /** Distributes the power of the plants on the map and switches the zones as it says. */
  public void refresh() {
    plants.clear(); // a shortage can leave plants that the walk did not reach
    PlantCount found = PlantFinder.find(map, plants);
    grid.distribute(found.capacity(), unmarked, plants);
    switchZones();
    events.overlaysChanged();
  }

  private void switchZones() {
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        char tile = map.getTile(x, y);
        if (isZoneCenter(tile)) {
          zones.updatePower(x, y, tile);
        }
      }
    }
  }
}
