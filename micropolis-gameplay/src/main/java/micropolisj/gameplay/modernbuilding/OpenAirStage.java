package micropolisj.gameplay.modernbuilding;

import static micropolisj.foundation.map.TileConstants.OPEN_AIR_STAGE;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.building.BuildingBehavior;
import micropolisj.gameplay.overlay.StationCoverage;

/** An open-air stage: while it has power, its culture raises the land value around it. */
final class OpenAirStage extends BuildingBehavior {

  private static final int STAGE_STRENGTH = 700;
  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 3;

  private final StationCoverage culture;

  OpenAirStage(CityParts parts) {
    super(parts);
    culture = parts.getScans().getCultureCoverage();
  }

  @Override
  protected void apply() {
    boolean powered = checkZonePower();
    count(CensusCounter.OPEN_AIR_STAGE);
    repairZoneEvery(REPAIR_INTERVAL, OPEN_AIR_STAGE, SIZE);
    if (powered) {
      culture.addStation(getXpos(), getYpos(), STAGE_STRENGTH);
    }
  }
}
