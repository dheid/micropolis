package micropolisj.presentation.client.update;

/** How a check for a newer release ended. */
public enum UpdateStatus {
  UP_TO_DATE,
  NEWER,
  /** No answer: no network, a timeout or an error status of the server. */
  OFFLINE,
  RATE_LIMITED,
  /** An answer that is too big, no JSON, incomplete or points somewhere else. */
  UNREADABLE,
  /** The running game does not know its version, so there is nothing to compare. */
  UNKNOWN_VERSION
}
