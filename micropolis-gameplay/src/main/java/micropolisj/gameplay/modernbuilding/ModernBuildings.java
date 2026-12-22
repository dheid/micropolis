package micropolisj.gameplay.modernbuilding;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.building.TileBehavior;

/** The behaviors of the buildings of the modern mode, for the table of the map scan. */
public final class ModernBuildings {

  private ModernBuildings() {}

  /** Each behavior by the name that {@code behavior=} of {@code tiles.rc} gives it. */
  public static Map<String, TileBehavior> behaviors(CityParts parts) {
    return ImmutableMap.of(
        "WIND",
        new WindPlant(parts),
        "SOLAR",
        new SolarPlant(parts),
        "MUSEUM",
        new Museum(parts),
        "TRAIN_STATION",
        new TrainStation(parts),
        "STAGE",
        new OpenAirStage(parts),
        "LARGE_PARK",
        new LargePark(parts),
        "CITY_HALL",
        new CityHall(parts));
  }
}
