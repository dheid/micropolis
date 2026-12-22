package micropolisj.gameplay.modernbuilding;

import static micropolisj.foundation.map.TileConstants.LARGE_PARK;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Zones;
import micropolisj.gameplay.building.BuildingBehavior;
import micropolisj.gameplay.overlay.StationCoverage;

/**
 * A large park: its culture raises the land value around it. It needs no power, so that it is
 * counted neither as a zone with power nor as one without.
 */
final class LargePark extends BuildingBehavior {

  private static final int PARK_STRENGTH = 500;
  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 3;

  private final StationCoverage culture;
  private final Zones zones;

  LargePark(CityParts parts) {
    super(parts);
    culture = parts.getScans().getCultureCoverage();
    zones = parts.getZones();
  }

  @Override
  protected void apply() {
    zones.updatePower(getXpos(), getYpos(), getTile());
    count(CensusCounter.LARGE_PARK);
    repairZoneEvery(REPAIR_INTERVAL, LARGE_PARK, SIZE);
    culture.addStation(getXpos(), getYpos(), PARK_STRENGTH);
  }
}
