package micropolisj.gameplay.view;

import java.util.OptionalInt;

/** What the trips of the last full year achieved (#1274). */
public interface TripStatistics {

  /**
   * The share of the trips of the last year that arrived, in percent; empty while that year had no
   * trip, as in a loaded city until its first year ends.
   */
  OptionalInt getArrivedPercent();

  /** The share of the year before the last one, empty if that year had no trip or is unknown. */
  OptionalInt getArrivedPercentBefore();

  /** The trips of the last year that found no destination in reach. */
  int getTripsWithoutDestination();

  /** The trips of the last year that found no road beside their zone. */
  int getTripsWithoutRoad();
}
