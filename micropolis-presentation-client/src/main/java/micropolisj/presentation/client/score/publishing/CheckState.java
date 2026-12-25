package micropolisj.presentation.client.score.publishing;

/** What the server says about a published run. */
public enum CheckState {
  /** It has no answer yet. */
  BEING_CHECKED,

  /** The run is in the lists. */
  LISTED,

  /** The run is not taken. */
  REFUSED,

  /** The removal of the run is done. */
  REMOVED,

  /** The answer is none that the game can trust. */
  UNKNOWN,

  /** The server could not be reached or did not answer in time. */
  OFFLINE
}
