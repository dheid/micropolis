package micropolisj.presentation.playtest.verify;

import com.fasterxml.jackson.annotation.JsonInclude;
import micropolisj.presentation.client.score.RunFacts;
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
    boolean accepted,
    @Nullable Integer value,
    @Nullable RunFacts facts,
    @Nullable RefusalReason reason) {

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
