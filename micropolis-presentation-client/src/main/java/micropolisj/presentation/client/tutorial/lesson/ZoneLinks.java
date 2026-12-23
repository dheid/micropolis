package micropolisj.presentation.client.tutorial.lesson;

import java.util.List;
import java.util.function.Predicate;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileView;
import micropolisj.foundation.map.ZoneType;
import micropolisj.presentation.client.tutorial.StepCondition;
import micropolisj.presentation.client.tutorial.ZonePlaces;

/**
 * Conditions about how zones stand to each other: side by side, which passes power on, or joined by
 * a road, which lets people get from one to the other. They read the tiles, as {@link
 * CityConditions} do.
 */
public final class ZoneLinks {

  private ZoneLinks() {}

  /** A zone of the type shares a side with a zone of the {@code neighbor} type. */
  public static StepCondition sideBySide(ZoneType type, ZoneType neighbor) {
    return city -> {
      List<CityLocation> neighbors = ZonePlaces.centersOf(city.tiles(), neighbor);
      return ZonePlaces.centersOf(city.tiles(), type).stream().anyMatch(beside(neighbors));
    };
  }

  /** A road leads from a zone of the type to a zone of the {@code other} type. */
  public static StepCondition joinedByRoad(ZoneType type, ZoneType other) {
    return city -> {
      RoadWays ways = waysFrom(city.tiles(), other);
      return ZonePlaces.centersOf(city.tiles(), type).stream().anyMatch(ways::lieBeside);
    };
  }

  /** A zone of the type has power and a road to a zone of the {@code other} type. */
  public static StepCondition suppliedOnTheRoadTo(ZoneType type, ZoneType other) {
    return city -> {
      RoadWays ways = waysFrom(city.tiles(), other);
      return ZonePlaces.centersOf(city.tiles(), type).stream()
          .anyMatch(powered(city.tiles()).and(ways::lieBeside));
    };
  }

  /**
   * One zone of the type has power, a road to a zone of the {@code neighbor} type and a side in
   * common with a powered one.
   */
  public static StepCondition suppliedBeside(ZoneType type, ZoneType neighbor) {
    return city -> {
      RoadWays ways = waysFrom(city.tiles(), neighbor);
      List<CityLocation> neighbors =
          ZonePlaces.centersOf(city.tiles(), neighbor).stream()
              .filter(powered(city.tiles()))
              .toList();
      return ZonePlaces.centersOf(city.tiles(), type).stream()
          .anyMatch(powered(city.tiles()).and(beside(neighbors)).and(ways::lieBeside));
    };
  }

  private static RoadWays waysFrom(TileView tiles, ZoneType type) {
    return new RoadWays(tiles, ZonePlaces.centersOf(tiles, type));
  }

  private static Predicate<CityLocation> powered(TileView tiles) {
    return center -> tiles.isTilePowered(center.getX(), center.getY());
  }

  private static Predicate<CityLocation> beside(List<CityLocation> neighbors) {
    return center ->
        neighbors.stream().anyMatch(neighbor -> ZonePlaces.areSideBySide(center, neighbor));
  }
}
