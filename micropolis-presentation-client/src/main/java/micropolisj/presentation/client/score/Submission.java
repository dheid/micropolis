package micropolisj.presentation.client.score;

import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import java.util.regex.Pattern;
import lombok.With;
import org.jspecify.annotations.Nullable;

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
 * @param state what became of it, as far as the game knows
 * @param sent the day, in UTC, it was last sent, {@code null} in a file of an earlier game
 * @param reason the name of the reason for which the server does not list it, if it gave one
 */
@With
public record Submission(
    @JsonProperty(required = true) long runId,
    ScoreBoard board,
    @JsonProperty(required = true) int value,
    String id,
    String deletionKey,
    @JsonFormat(with = JsonFormat.Feature.READ_UNKNOWN_ENUM_VALUES_USING_DEFAULT_VALUE)
        SubmissionState state,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable LocalDate sent,
    @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String reason) {

  private static final Pattern ID =
      Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");

  private static final Pattern DELETION_KEY = Pattern.compile("[0-9a-f]{64}");

  private static final Pattern REASON = Pattern.compile("[A-Z_]{1,40}");

  /** A publication of which neither the day nor a reason is known. */
  public Submission(
      long runId,
      ScoreBoard board,
      int value,
      String id,
      String deletionKey,
      SubmissionState state) {
    this(runId, board, value, id, deletionKey, state, /* sent= */ null, /* reason= */ null);
  }

  /** Refuses values that no publication has. */
  public Submission {
    checkNotNull(board);
    checkNotNull(state);
    checkArgument(value >= 0, "negative value: %s", value);
    checkArgument(ID.matcher(id).matches(), "no id of a submission");
    checkArgument(DELETION_KEY.matcher(deletionKey).matches(), "no deletion key");
    // a damaged reason must not cost the key
    reason = reason != null && REASON.matcher(reason).matches() ? reason : null;
  }

  /** Leaves out the deletion key, so that no log can ever hold it. */
  @Override
  public String toString() {
    return "Submission[" + id + ", " + state + "]";
  }
}
