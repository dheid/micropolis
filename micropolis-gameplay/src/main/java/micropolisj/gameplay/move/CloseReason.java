package micropolisj.gameplay.move;

/** Why a run can no longer be replayed from its log. */
public enum CloseReason {
  /** The city went back to an earlier moment. */
  WENT_BACK,
  /** The player made more moves than a log keeps. */
  TOO_LONG,
  /** Something changed the city that no move describes. */
  UNKNOWN_CHANGE
}
