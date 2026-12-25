package micropolisj.presentation.client.score;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;

/** What the game knows about a run that it sent to the server. */
public enum SubmissionState {
  /**
   * The run was sent, or was about to be, and it is not known whether it arrived. A state that only
   * a newer game knows is read as this one, so that the deletion key is kept.
   */
  @JsonEnumDefaultValue
  UNCONFIRMED,

  /** The server took it and has not said yet what became of it. */
  TAKEN,

  /** The run is in the public lists. */
  LISTED,

  /** The server does not list the run. */
  REFUSED,

  /** The server took it and, long after, says nothing about it any more. */
  UNANSWERED,

  /**
   * The server took the request to remove it. The key is kept until the signed status of the run is
   * gone.
   */
  REMOVING
}
