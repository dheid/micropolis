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

  /** The server took it. */
  TAKEN
}
