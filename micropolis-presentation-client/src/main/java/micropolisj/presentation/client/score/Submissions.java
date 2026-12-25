package micropolisj.presentation.client.score;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What the player published. It has no limit and forgets nothing by itself, because a deletion key
 * that is lost cannot be made again.
 */
public final class Submissions {

  private final Map<String, Submission> byId = new LinkedHashMap<>();

  /** Takes up a publication, instead of the one with its id. */
  public void keep(Submission submission) {
    byId.put(submission.id(), submission);
  }

  /** Drops a publication of which the server has nothing. */
  public void forget(Submission submission) {
    byId.remove(submission.id());
  }

  /** The publication of the result of which it is not known whether it arrived. */
  public Optional<Submission> unconfirmed(ScoreEntry entry) {
    return byId.values().stream()
        .filter(submission -> submission.state() == SubmissionState.UNCONFIRMED)
        .filter(submission -> isOf(submission, entry))
        .findFirst();
  }

  /** The publication with that id. */
  public Optional<Submission> find(String id) {
    return Optional.ofNullable(byId.get(id));
  }

  /** The publications of the result, the oldest first. */
  public List<Submission> allOf(ScoreEntry entry) {
    return byId.values().stream().filter(submission -> isOf(submission, entry)).toList();
  }

  private static boolean isOf(Submission submission, ScoreEntry entry) {
    return submission.runId() == entry.runId()
        && submission.board().equals(entry.board())
        && submission.value() == entry.value();
  }

  /** The publications, the oldest first. */
  public List<Submission> all() {
    return List.copyOf(byId.values());
  }
}
