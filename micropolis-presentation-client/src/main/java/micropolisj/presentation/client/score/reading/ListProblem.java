package micropolisj.presentation.client.score.reading;

/** Why a list is missing or older than it could be. */
public enum ListProblem {
  /** No connection, or no answer in time. */
  OFFLINE,
  /** The server answered that it cannot give the file now. */
  UNAVAILABLE,
  /** The file is too large, not signed by the checker or not what a list holds. */
  DAMAGED,
  /** The server gave an older list than the one the game already has. */
  OUTDATED
}
