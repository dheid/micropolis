package micropolisj.presentation.client.history;

import java.util.function.Consumer;
import java.util.function.IntSupplier;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.checkpoint.CityCheckpoints;
import micropolisj.gameplay.move.CaptureMove;
import micropolisj.gameplay.move.DisasterCaptureMove;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.simulation.SimulationTime;

/**
 * Keeps the moments of one city as it is played and brings it back to them. A loaded or founded
 * city starts its own.
 */
@RequiredArgsConstructor
public final class TimeTravel {

  private static final int WEEKS_PER_YEAR = 48;

  private final CityCheckpoints checkpoints;
  private final SimulationTime time;
  private final IntSupplier population;
  private final Consumer<PlayerMove> notes;
  @Getter private final CityTimeline timeline;
  private int keptYear = -1;

  public TimeTravel(
      CityCheckpoints checkpoints,
      SimulationTime time,
      IntSupplier population,
      Consumer<PlayerMove> notes) {
    this(checkpoints, time, population, notes, new CityTimeline());
  }

  /** The simulation has finished a step: a new year, and the first step, are kept. */
  public void stepped() {
    int year = time.getCityTime() / WEEKS_PER_YEAR;
    if (year != keptYear) {
      if (!isKept(year)) {
        timeline.record(now(MomentKind.YEAR));
      }
      keptYear = year;
    }
  }

  /** A disaster is about to change the city. */
  public void disasterStarting() {
    timeline.record(now(MomentKind.BEFORE_DISASTER));
  }

  /**
   * Brings the city back to a moment; see {@link CityTimeline#travelTo}.
   *
   * @param branch the branch that holds the moment
   */
  public void travelTo(Branch branch, Moment moment) {
    timeline.travelTo(branch, moment, now(MomentKind.LEFT));
    checkpoints.restore(moment.checkpoint());
    keptYear = moment.cityTime() / WEEKS_PER_YEAR;
  }

  /** Whether a timeline taken up again already holds this year. */
  private boolean isKept(int year) {
    return keptYear < 0
        && timeline.current().moments().stream()
            .anyMatch(moment -> moment.cityTime() / WEEKS_PER_YEAR == year);
  }

  private Moment now(MomentKind kind) {
    CityCheckpoint checkpoint = checkpoints.capture();
    // a capture draws a new seed, so a replay has to make it too
    notes.accept(
        kind == MomentKind.BEFORE_DISASTER ? new DisasterCaptureMove() : new CaptureMove());
    return new Moment(kind, time.getCityTime(), population.getAsInt(), checkpoint);
  }
}
