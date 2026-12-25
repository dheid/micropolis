package micropolisj.gameplay.replay;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

/**
 * The record of a run and the simulation it was played with, as {@link MoveCodec} writes it.
 *
 * @param simulation the {@link SimulationVersion number of the simulation} at the start of the run;
 *     a run is only continued by a game with the same number, so it holds for every reload too
 * @param run how the run started and what the player did
 */
public record SavedRun(int simulation, RunRecord run) {

  /** Refuses a number that no simulation has. */
  public SavedRun {
    checkArgument(simulation > 0, "no simulation number: %s", simulation);
    checkNotNull(run);
  }
}
