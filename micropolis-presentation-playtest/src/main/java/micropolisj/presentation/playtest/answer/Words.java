package micropolisj.presentation.playtest.answer;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** Names for the numbers the engine uses for kinds of things, taken from the game's texts. */
public final class Words {

  private static final String UNKNOWN = "UNKNOWN";

  private static final List<String> BUILDINGS =
      List.of(
          "CLEAR",
          "WATER",
          "TREES",
          "RUBBLE",
          "FLOOD",
          "RADIOACTIVE_WASTE",
          "FIRE",
          "ROAD",
          "POWER_LINE",
          "RAIL",
          "RESIDENTIAL",
          "COMMERCIAL",
          "INDUSTRIAL",
          "SEAPORT",
          "AIRPORT",
          "COAL_POWER_PLANT",
          "FIRE_DEPARTMENT",
          "POLICE_DEPARTMENT",
          "STADIUM",
          "NUCLEAR_POWER_PLANT",
          "DRAW_BRIDGE",
          "RADAR_DISH",
          "FOUNTAIN",
          UNKNOWN,
          "STADIUM_GAME",
          UNKNOWN,
          "NUCLEAR_REACTOR",
          UNKNOWN,
          "HOSPITAL",
          "CHURCH",
          "PARK",
          "COAL_SMOKE",
          "WIND_POWER_PLANT",
          "SOLAR_POWER_PLANT",
          "MUSEUM",
          "OPEN_AIR_STAGE",
          "LARGE_PARK",
          "CITY_HALL",
          "TRAIN_STATION",
          "WIDE_ROAD",
          "FOUNDERS_STATUE",
          "GRAND_FOUNTAIN",
          "CLOCK_TOWER",
          "TRIUMPHAL_ARCH",
          "GOLDEN_OBELISK");

  private static final List<String> POPULATION_DENSITIES =
      List.of("LOW", "MEDIUM", "HIGH", "VERY_HIGH");
  private static final List<String> LAND_VALUES =
      List.of("SLUM", "LOWER_CLASS", "MIDDLE_CLASS", "HIGH");
  private static final List<String> CRIME_LEVELS =
      List.of("SAFE", "LIGHT", "MODERATE", "DANGEROUS");
  private static final List<String> POLLUTION_LEVELS =
      List.of("NONE", "MODERATE", "HEAVY", "VERY_HEAVY");
  private static final List<String> GROWTH_RATES =
      List.of("DECLINING", "STABLE", "SLOW_GROWTH", "FAST_GROWTH");
  private static final List<String> TRAFFIC_LEVELS = List.of("NONE", "LIGHT", "HEAVY", "JAMMED");
  private static final List<String> SIZE_CLASSES =
      List.of("VILLAGE", "TOWN", "CITY", "CAPITAL", "METROPOLIS", "MEGALOPOLIS");

  // the engine numbers these descriptions in one row, each kind starting where the last ends
  private static final int FIRST_DENSITY = 1;
  private static final int FIRST_LAND_VALUE = 5;
  private static final int FIRST_CRIME_LEVEL = 9;
  private static final int FIRST_POLLUTION_LEVEL = 13;
  private static final int FIRST_GROWTH_RATE = 17;
  private static final int FIRST_TRAFFIC_LEVEL = 1;

  private Words() {}

  public static String building(int number) {
    return word(BUILDINGS, number);
  }

  public static String density(int number) {
    return word(POPULATION_DENSITIES, number - FIRST_DENSITY);
  }

  public static String landValue(int number) {
    return word(LAND_VALUES, number - FIRST_LAND_VALUE);
  }

  public static String crime(int number) {
    return word(CRIME_LEVELS, number - FIRST_CRIME_LEVEL);
  }

  public static String pollution(int number) {
    return word(POLLUTION_LEVELS, number - FIRST_POLLUTION_LEVEL);
  }

  public static String growth(int number) {
    return word(GROWTH_RATES, number - FIRST_GROWTH_RATE);
  }

  /** The name of a traffic level, or null where traffic is not rated (level 0). */
  public static @Nullable String traffic(int number) {
    return number == 0 ? null : word(TRAFFIC_LEVELS, number - FIRST_TRAFFIC_LEVEL);
  }

  static String sizeClass(int cityClass) {
    return word(SIZE_CLASSES, cityClass);
  }

  private static String word(List<String> words, int index) {
    return index < 0 || index >= words.size() ? UNKNOWN : words.get(index);
  }
}
