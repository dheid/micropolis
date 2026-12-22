package micropolisj.gameplay.modernbuilding;

import static micropolisj.foundation.map.TileConstants.TRAIN_STATION;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.building.BuildingBehavior;

/** A train station: it needs power and is counted; trips change between road and rail there. */
final class TrainStation extends BuildingBehavior {

  private static final int REPAIR_INTERVAL = 8;
  private static final int SIZE = 3;

  TrainStation(CityParts parts) {
    super(parts);
  }

  @Override
  protected void apply() {
    checkZonePower();
    count(CensusCounter.TRAIN_STATION);
    repairZoneEvery(REPAIR_INTERVAL, TRAIN_STATION, SIZE);
  }
}
