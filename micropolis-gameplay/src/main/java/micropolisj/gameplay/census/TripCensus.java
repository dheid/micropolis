package micropolisj.gameplay.census;

import java.util.OptionalInt;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import micropolisj.gameplay.view.TripStatistics;

/**
 * Counts how the trips of the zones end, a year at a time (#1274). It counts in every mode, because
 * counting changes nothing; the front ends show it in the modern mode. The counts are part of the
 * checkpoints but not of the city file, so a loaded city has no share until its first year ends.
 */
public final class TripCensus implements TripStatistics, Checkpointed {

  private static final int PERCENT = 100;
  private static final int NO_SHARE = -1;

  /** The result of a trip that found a destination, as {@code TrafficGen.makeTraffic} gives it. */
  private static final int ARRIVED = 1;

  /** The result of a trip that found no destination in reach. */
  private static final int NO_DESTINATION = 0;

  private int arrived;
  private int withoutDestination;
  private int withoutRoad;

  private int lastArrived;
  private int lastWithoutDestination;
  private int lastWithoutRoad;

  /** The share of the year before the last one, or {@link #NO_SHARE}. */
  private int percentBefore = NO_SHARE;

  /** Counts a trip with the result {@code TrafficGen.makeTraffic} gave: 1, 0 or -1 (no road). */
  public void record(int result) {
    switch (result) {
      case ARRIVED -> arrived++;
      case NO_DESTINATION -> withoutDestination++;
      default -> withoutRoad++;
    }
  }

  /** Makes the running year the last one and starts a new year. */
  public void closeYear() {
    OptionalInt last = getArrivedPercent();
    percentBefore = last.orElse(NO_SHARE);
    lastArrived = arrived;
    lastWithoutDestination = withoutDestination;
    lastWithoutRoad = withoutRoad;
    arrived = 0;
    withoutDestination = 0;
    withoutRoad = 0;
  }

  /** Forgets both years, as a city that was just loaded. */
  public void clear() {
    closeYear();
    closeYear();
  }

  @Override
  public OptionalInt getArrivedPercent() {
    long trips = (long) lastArrived + lastWithoutDestination + lastWithoutRoad;
    return trips == 0
        ? OptionalInt.empty()
        : OptionalInt.of((int) (lastArrived * (long) PERCENT / trips));
  }

  @Override
  public OptionalInt getArrivedPercentBefore() {
    return percentBefore == NO_SHARE ? OptionalInt.empty() : OptionalInt.of(percentBefore);
  }

  @Override
  public int getTripsWithoutDestination() {
    return lastWithoutDestination;
  }

  @Override
  public int getTripsWithoutRoad() {
    return lastWithoutRoad;
  }

  @Override
  public void sync(StateCursor state) {
    arrived = state.sync(arrived);
    withoutDestination = state.sync(withoutDestination);
    withoutRoad = state.sync(withoutRoad);
    lastArrived = state.sync(lastArrived);
    lastWithoutDestination = state.sync(lastWithoutDestination);
    lastWithoutRoad = state.sync(lastWithoutRoad);
    state.since(
        StateLayout.TRIP_HISTORY,
        history -> percentBefore = history.sync(percentBefore),
        () -> percentBefore = NO_SHARE);
  }
}
