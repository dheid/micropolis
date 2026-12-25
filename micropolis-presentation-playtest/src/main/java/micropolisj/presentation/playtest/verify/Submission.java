package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.client.score.ScoreBoard;

/**
 * What a player says about a submitted run.
 *
 * @param board the list the result is for, written as in the score file of the game
 * @param value the points or weeks; only compared with the replay, never taken
 */
record Submission(
    @JsonProperty(required = true) ScoreBoard board, @JsonProperty(required = true) int value) {

  /** A submission is a few hundred bytes. */
  static final int MAX_BYTES = 4096;

  Submission {
    checkNotNull(board);
  }

  /**
   * The submission of the bytes.
   *
   * @throws tools.jackson.core.JacksonException if they are none
   * @throws IllegalArgumentException if they are {@code null}
   */
  static Submission parse(byte[] json) {
    return StrictJson.read(json, Submission.class);
  }
}
