package micropolisj.gameplay.modernbuilding;

import static micropolisj.foundation.map.TileConstants.MUSEUM;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.building.BuildingBehavior;
import micropolisj.gameplay.overlay.StationCoverage;

/** A museum: while it has power, its culture raises the land value around it. */
final class Museum extends BuildingBehavior {

  private static final int MUSEUM_STRENGTH = 1000;
  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 3;

  private final StationCoverage culture;

  Museum(CityParts parts) {
    super(parts);
    culture = parts.getScans().getCultureCoverage();
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.MUSEUM);
    repairZoneEvery(REPAIR_INTERVAL, MUSEUM, SIZE);
    if (powered) {
      culture.addStation(getXpos(), getYpos(), MUSEUM_STRENGTH);
    }
  }
}
