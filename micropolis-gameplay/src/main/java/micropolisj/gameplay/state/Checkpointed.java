package micropolisj.gameplay.state;

/** A part of a city with state that a city file does not keep. */
@FunctionalInterface
public interface Checkpointed {

  /**
   * Writes the state of this part into a checkpoint or takes it back from one, depending on the
   * cursor, so that both happen in the same order.
   */
  void sync(StateCursor state);
}
