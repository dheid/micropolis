package micropolisj.gameplay.modernbuilding;

import static micropolisj.foundation.map.TileConstants.CITY_HALL;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.building.BuildingBehavior;
import micropolisj.gameplay.overlay.OverlayScans;

/** A city hall: while it has power, it is another center of the city. */
final class CityHall extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 3;

  private final OverlayScans scans;

  CityHall(CityParts parts) {
    super(parts);
    scans = parts.getScans();
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.CITY_HALL);
    repairZoneEvery(REPAIR_INTERVAL, CITY_HALL, SIZE);
    if (powered) {
      scans.getCenters().addHall(getXpos(), getYpos());
    }
  }
}
