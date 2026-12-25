package micropolisj.gameplay.replay;

/** Why a record cannot be replayed. */
public enum ReplayProblem {
  /** The run lasts longer than a replay follows it. */
  TOO_LONG,
  /** The caller did not want to wait for the end. */
  STOPPED,
  /** A move has values that no player can choose. */
  INVALID_MOVE,
  /** The moves do not lead to what the record says happened. */
  DIVERGED,
  /** The city of the record could not be built or played. */
  FAILED
}
