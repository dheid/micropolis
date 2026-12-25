package micropolisj.gameplay.replay;

import static com.google.common.base.Preconditions.checkNotNull;

import java.io.InputStream;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import micropolisj.gameplay.City;
import micropolisj.gameplay.scenario.Scenario;

/**
 * Plays a record again, without a player and without a display. The city is founded as the game
 * founds it and takes the moves at their frames, so the same record always gives the same city and
 * run. A record of somebody else is untrusted: its moves are checked before the city sees them, and
 * what the game does not offer is answered with a {@link ReplayException}.
 */
public final class RunReplayer {

  /** The longest run that is replayed: 60 years of 48 weeks of 16 steps of 2 frames. */
  public static final long MAX_FRAMES = 60L * 48 * 16 * 2;

  private final Function<Scenario, InputStream> scenarioFiles;

  /**
   * @param scenarioFiles opens the city file of a scenario as the game ships it
   */
  public RunReplayer(Function<Scenario, InputStream> scenarioFiles) {
    this.scenarioFiles = checkNotNull(scenarioFiles);
  }

  /**
   * The results of the record, computed from its moves alone.
   *
   * @param stop asked before every frame and every move, true to end the replay
   * @throws ReplayException if the record cannot be replayed
   */
  public ReplayResult replay(RunRecord record, BooleanSupplier stop) throws ReplayException {
    return replay(record, stop, city -> {});
  }

  /**
   * Like {@link #replay(RunRecord, BooleanSupplier)}, and lets the caller watch the city that is
   * played. Watching must only read the city, or the replay is no longer the one of the record.
   *
   * @param watcher gets the city once it is founded, before its first frame, and every city that a
   *     move opens again in its place
   */
  public ReplayResult replay(RunRecord record, BooleanSupplier stop, Consumer<City> watcher)
      throws ReplayException {
    return play(record, stop, watcher).result();
  }

  /** The city as the record leaves it. */
  ReplayedCity play(RunRecord record, BooleanSupplier stop) throws ReplayException {
    return play(record, stop, city -> {});
  }

  private ReplayedCity play(RunRecord record, BooleanSupplier stop, Consumer<City> watcher)
      throws ReplayException {
    MoveChecks.check(record);
    MoveQueue moves = new MoveQueue(record);
    ReplayedCity city = new ReplayedCity(RunFoundings.found(record, scenarioFiles), moves, watcher);
    while (moves.hasNext() || city.getFrame() < moves.endFrame()) {
      if (stop.getAsBoolean()) {
        throw new ReplayException(ReplayProblem.STOPPED, "stopped at frame " + city.getFrame());
      }
      if (moves.hasNext() && city.getFrame() >= moves.nextFrame()) {
        city.apply(moves.take());
      } else {
        city.animate();
      }
    }
    return city;
  }
}
