package micropolisj.presentation.playtest.verify;

import static com.google.common.base.Preconditions.checkArgument;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import micropolisj.presentation.client.score.RunFacts;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.playtest.protocol.Protocol;
import org.jspecify.annotations.Nullable;

/**
 * What the checker says about a submitted run. It holds only what the replay computed, nothing of
 * the submission.
 *
 * @param accepted whether the result goes into the lists
 * @param value the value of the replay, {@code null} for a refused run
 * @param facts what the replayed city was like, {@code null} for a refused run
 * @param reason why the run is refused, {@code null} for an accepted one
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
record Verdict(
    @JsonProperty(required = true) boolean accepted,
    @Nullable Integer value,
    @Nullable RunFacts facts,
    @Nullable RefusalReason reason) {

  /** A verdict is a few hundred bytes. */
  static final int MAX_BYTES = 4096;

  /** Refuses a mix of both kinds of verdict. */
  Verdict {
    if (accepted) {
      checkArgument(value != null && value >= 0 && reason == null, "no accepted verdict");
    } else {
      checkArgument(value == null && facts == null && reason != null, "no refused verdict");
    }
  }

  /**
   * The verdict of a file.
   *
   * @throws tools.jackson.core.JacksonException if it holds none
   * @throws IllegalArgumentException if it holds {@code null}
   */
  static Verdict parse(byte[] json) {
    return StrictJson.read(json, Verdict.class);
  }

  static Verdict accepted(int value, @Nullable RunFacts facts) {
    return new Verdict(/* accepted= */ true, value, facts, /* reason= */ null);
  }

  static Verdict refused(RefusalReason reason) {
    return new Verdict(/* accepted= */ false, /* value= */ null, /* facts= */ null, reason);
  }

  /** The verdict file. */
  byte[] toJson() {
    return Protocol.JSON.writeValueAsBytes(this);
  }

  /** The verdict in a word, for the log. */
  String outcome() {
    return reason == null ? "ACCEPTED" : reason.name();
  }
}
