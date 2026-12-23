package micropolisj.presentation.client.hint;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntPredicate;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.view.UnpoweredZones;
import micropolisj.gameplay.view.ZoneCause;

/** Looks for the situations of one city that the hints explain, when asked for one. */
final class Situations {
  private static final int WEEKS_PER_YEAR = 48;

  @Getter(AccessLevel.PACKAGE)
  private WatchedCity city;

  private final Set<Hint> reported = EnumSet.noneOf(Hint.class);
  private int searchedYear = -1;

  Situations(WatchedCity city) {
    this.city = checkNotNull(city);
  }

  /** Looks at another city from now on, which has reported nothing yet. */
  void follow(WatchedCity next) {
    city = checkNotNull(next);
    reported.clear();
    searchedYear = -1;
  }

  /** The city reported what the hint explains. */
  void report(Hint hint) {
    reported.add(hint);
  }

  Optional<Finding> find(Hint hint) {
    return switch (hint) {
      case NO_FUNDS -> findIf(city.funds().getAsInt() <= 0);
      case BROWNOUT ->
          reported.contains(hint)
              ? Optional.of(new Finding(firstUnpowered().orElse(null)))
              : Optional.empty();
      case UNPOWERED_ZONE -> firstUnpowered().map(Finding::new);
      case ROADLESS_ZONE -> city.zones().zonesWithoutRoad().stream().findFirst().map(Finding::new);
      case NO_DESTINATION -> homesWithoutDestination().map(Finding::new);
      case RAILS_WITHOUT_STATION ->
          reported.contains(hint)
              ? firstTile(TileConstants::isRail).map(Finding::new)
              : Optional.empty();
    };
  }

  private static Optional<Finding> findIf(boolean holds) {
    return holds ? Optional.of(new Finding(null)) : Optional.empty();
  }

  private Optional<CityLocation> firstUnpowered() {
    return UnpoweredZones.centers(city.tiles()).stream().findFirst();
  }

  // the census counts the failed trips of a year, so one search of the map a year is enough
  private Optional<CityLocation> homesWithoutDestination() {
    int year = city.cityTime().getAsInt() / WEEKS_PER_YEAR;
    if (year == searchedYear || city.tripsWithoutDestination().getAsInt() == 0) {
      return Optional.empty();
    }
    searchedYear = year;
    return firstPlace(place -> {
      int tile = city.tiles().getTile(place.getX(), place.getY());
      return TileConstants.isResidentialZoneAny(tile)
          && TileConstants.isZoneCenter(tile)
          && city.zones()
              .statusAt(place.getX(), place.getY())
              .getCauses()
              .contains(ZoneCause.NO_DESTINATION_IN_REACH);
    });
  }

  private Optional<CityLocation> firstTile(IntPredicate wanted) {
    return firstPlace(place -> wanted.test(city.tiles().getTile(place.getX(), place.getY())));
  }

  private Optional<CityLocation> firstPlace(Predicate<CityLocation> wanted) {
    int width = city.tiles().getWidth();
    return IntStream.range(0, width * city.tiles().getHeight())
        .mapToObj(tile -> new CityLocation(tile % width, tile / width))
        .filter(wanted)
        .findFirst();
  }
}
