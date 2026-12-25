package micropolisj.presentation.client.score;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.regex.Pattern;

/**
 * One publication of a result: the random id the server knows the run by and the key that removes
 * it again. It outlives its entry in the list, because without the key the run could never be taken
 * back.
 *
 * @param runId the local run of the result
 * @param board the board of the result
 * @param value the points or weeks that were sent
 * @param id the random UUID of this publication
 * @param deletionKey 64 hex digits that prove who may remove the run
 * @param state whether the server has it
 */
public record Submission(
    @JsonProperty(required = true) long runId,
    ScoreBoard board,
    @JsonProperty(required = true) int value,
    String id,
    String deletionKey,
    @JsonFormat(with = JsonFormat.Feature.READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE)
        SubmissionState state) {

  private static final Pattern ID =
      Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

  private static final Pattern DELETION_KEY = Pattern.compile("[0-9a-f]{64}");

  /** Refuses values that no publication has. */
  public Submission {
    checkNotNull(board);
    checkNotNull(state);
    checkArgument(value >= 0, "negative value: %s", value);
    checkArgument(ID.matcher(id).matches(), "no id of a submission");
    checkArgument(DELETION_KEY.matcher(deletionKey).matches(), "no deletion key");
  }

  /** The same publication once the server has it. */
  public Submission taken() {
    return new Submission(runId, board, value, id, deletionKey, SubmissionState.TAKEN);
  }

  /** Leaves out the deletion key, so that no log can ever hold it. */
  @Override
  public String toString() {
    return "Submission[" + id + ", " + state + "]";
  }
}
