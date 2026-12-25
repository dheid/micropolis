package micropolisj.presentation.client.score.weekly;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.TerrainShares;
import micropolisj.gameplay.replay.RunFoundings;

/**
 * The map of a week, the same on every computer.
 *
 * @param week the ISO week, such as {@code 2027-W03}
 * @param seed the seed that generates the map
 * @param level the difficulty of the week
 */
public record WeeklyMap(String week, long seed, int level) {

  /** The most water in percent that a map of the week has, so that there is room for a city. */
  private static final int MOST_WATER = 45;

  /**
   * The map of the ISO week of a date in UTC. It generates up to 20 maps, to choose one with enough
   * land.
   */
  public static WeeklyMap onDay(LocalDate day) {
    String week = WeekSeeds.nameOf(day);
    long seed = WeekSeeds.choose(week, WeeklyMap::hasEnoughLand);
    return new WeeklyMap(week, seed, WeekSeeds.levelOf(day));
  }

  /** The map of the current week, which begins on Monday at midnight UTC in every time zone. */
  public static WeeklyMap current(Clock clock) {
    return onDay(clock.instant().atOffset(ZoneOffset.UTC).toLocalDate());
  }

  private static boolean hasEnoughLand(long seed) {
    City city = new City(new Random(0));
    RunFoundings.generateMap(city, seed);
    return TerrainShares.ofTiles(city.getCityMap()).water() <= MOST_WATER;
  }
}
