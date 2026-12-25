package micropolisj.presentation.playtest.verify;

import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Optional;
import micropolisj.presentation.client.score.online.RefusalReason;
import org.jspecify.annotations.Nullable;

/**
 * A run that cannot be read here. It may be one of a newer game than this program, so the replay,
 * which is the game of the run, says what becomes of it.
 *
 * @param head what every version of the game says of a run, if the submission says that much
 * @param verdict what the replay said, if it has said anything
 */
record UnreadRun(Optional<SubmissionHead> head, Optional<Verdict> verdict) {

  private static final Logger LOG = System.getLogger(UnreadRun.class.getName());

  /** What a request for removal must fit, if the run says it. */
  Optional<String> key() {
    return head.map(SubmissionHead::key);
  }

  /**
   * Why the run is refused; {@code null} if it waits. A run that the replay accepted waits, so that
   * the sign of life turns bad. Without a game nothing replays it, so it is damaged.
   */
  @Nullable RefusalReason refusal(String id) {
    if (verdict.isEmpty()) {
      return head.isEmpty() ? RefusalReason.DAMAGED : null;
    }
    RefusalReason reason = verdict.get().reason();
    if (reason == null) {
      LOG.log(
          Level.WARNING,
          id + ": the replay accepted a run that cannot be read here, build a new image");
    }
    return reason;
  }
}
