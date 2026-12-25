package micropolisj.presentation.client.score.online;

/** What became of a run. */
public enum StatusState {
  /** It is in the lists. */
  LISTED,
  /** It is not taken. */
  REFUSED,
  /** Its removal is done: neither an entry nor a waiting run is left of it. */
  REMOVED
}
