package micropolisj.gameplay.replay;

/**
 * The number of the simulation, which tells whether the moves of a run still give the same result.
 * It is no version of the game: most releases keep it.
 */
public final class SimulationVersion {

  /**
   * The number of this simulation. It must rise with every change after which some old record gives
   * another result: a change of the rules, of the balancing values, of the order of the draws of
   * chance, of the generated maps, of the shipped scenario files or of what a move does. It must
   * not rise for anything else, because a rise ends the publishing of every run that is under way.
   */
  public static final int CURRENT = 1;

  private SimulationVersion() {}
}
