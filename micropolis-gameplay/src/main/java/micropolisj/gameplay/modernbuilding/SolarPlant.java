package micropolisj.gameplay.modernbuilding;

import static micropolisj.foundation.map.TileConstants.SOLAR_PLANT;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.PowerGrid;
import micropolisj.gameplay.building.BuildingBehavior;

/** A field of solar panels: a source of the power grid that neither pollutes nor melts down. */
final class SolarPlant extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 3;

  private final PowerGrid grid;

  SolarPlant(CityParts parts) {
    super(parts);
    grid = parts.getPowerGrid();
  }

  @Override
  protected void apply() {
    checkZonePower();
    count(CensusCounter.SOLAR_PLANT);
    repairZoneEvery(REPAIR_INTERVAL, SOLAR_PLANT, SIZE);
    grid.addPlant(getXpos(), getYpos());
  }
}
