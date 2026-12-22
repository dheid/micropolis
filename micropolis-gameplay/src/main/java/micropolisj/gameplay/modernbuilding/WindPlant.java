package micropolisj.gameplay.modernbuilding;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.PowerGrid;
import micropolisj.gameplay.building.BuildingBehavior;

/** A wind turbine on one tile: a source of the power grid that neither pollutes nor melts down. */
final class WindPlant extends BuildingBehavior {

  private final PowerGrid grid;

  WindPlant(CityParts parts) {
    super(parts);
    grid = parts.getPowerGrid();
  }

  @Override
  protected void apply() {
    checkZonePower();
    count(CensusCounter.WIND_PLANT);
    grid.addPlant(getXpos(), getYpos());
  }
}
