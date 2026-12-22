package micropolisj.gameplay.route;

import java.util.function.LongSupplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.overlay.OverlayScans;
import micropolisj.gameplay.setting.CityRule;

/**
 * Counts the reliefs of the trips of a city: whatever may make a trip cheaper or add a goal. These
 * are the decay or restoring of traffic and visits, a new road, wide road, rail or destination, a
 * new map, the capacity of rails, which decides whether the trains on a rail cost a trip, and the
 * rule that makes wide roads cheaper.
 */
@RequiredArgsConstructor
final class TripReliefs implements LongSupplier {

  private final CityMap map;
  private final OverlayScans scans;
  private final CitySettings settings;

  /** A count that differs from an earlier one if there was a relief since. */
  @Override
  public long getAsLong() {
    long counted = (long) map.getTripReliefs() + scans.getTripReliefs();
    int switched =
        (settings.has(CityRule.RAIL_CAPACITY) ? 1 : 0)
            + (settings.has(CityRule.WIDE_ROADS) ? 2 : 0);
    return 4 * counted + switched;
  }
}
