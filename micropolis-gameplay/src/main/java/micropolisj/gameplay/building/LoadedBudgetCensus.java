package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.HTRFBASE;
import static micropolisj.foundation.map.TileConstants.getTileBehavior;
import static micropolisj.foundation.map.TileConstants.isCombustible;

import com.google.common.collect.EnumMultiset;
import com.google.common.collect.Multiset;
import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.census.BudgetCensus;

/**
 * The numbers the budget of a loaded city is based on until its first map scan, because a city file
 * does not keep them. It counts the map as {@link MapScan} does, but changes nothing.
 */
public final class LoadedBudgetCensus {

  /** What a bridge counts on top of a tile of road, as it costs more to maintain. */
  static final int BRIDGE_SURCHARGE = 4;

  private LoadedBudgetCensus() {}

  public static BudgetCensus count(CityMap map, int totalPopulation) {
    Multiset<CensusCounter> counts = EnumMultiset.create(CensusCounter.class);
    for (int x = 0; x < map.getWidth(); x++) {
      for (int y = 0; y < map.getHeight(); y++) {
        add(counts, map.getTile(x, y));
      }
    }
    return new BudgetCensus(
        totalPopulation,
        counts.count(CensusCounter.ROAD),
        counts.count(CensusCounter.RAIL),
        counts.count(CensusCounter.FIRE_STATION),
        counts.count(CensusCounter.POLICE_STATION));
  }

  private static void add(Multiset<CensusCounter> counts, int tile) {
    String behavior = getTileBehavior(tile);
    if (behavior == null) {
      return;
    }
    switch (behavior) {
      case "ROAD" -> counts.add(CensusCounter.ROAD, roadUnits(tile));
      case "RAIL" -> counts.add(CensusCounter.RAIL);
      case "FIRESTATION" -> counts.add(CensusCounter.FIRE_STATION);
      case "POLICESTATION" -> counts.add(CensusCounter.POLICE_STATION);
      default -> {
        // the budget does not pay for anything else
      }
    }
  }

  /**
   * A bridge, a road with heavy traffic and a wide road, whose numbers lie above all roads, count
   * more, as in {@link TerrainBehavior}.
   */
  static int roadUnits(int tile) {
    int units = 1;
    if (!isCombustible(tile)) {
      units += BRIDGE_SURCHARGE;
    }
    if (tile >= HTRFBASE) {
      units++;
    }
    return units;
  }
}
