package micropolisj.presentation.client.score.sharing;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.publishing.CheckState;
import micropolisj.presentation.client.score.publishing.RunCheck;
import org.jspecify.annotations.Nullable;

/**
 * Writes what the server says about the publications into the file, because it forgets a final
 * answer after 30 days. Only the thread of the user interface may use it.
 */
@RequiredArgsConstructor
final class StatusAnswers {

  /** After this long without an answer none can be expected, as the server keeps one 30 days. */
  private static final int DAYS_OF_AN_ANSWER = 35;

  private final KeptScores scores;
  private final Clock clock;

  /** Whether the server is still to be asked about the publication. */
  boolean isWaiting(Submission submission) {
    return submission.state() == SubmissionState.TAKEN
        || submission.state() == SubmissionState.REMOVING
        || (submission.state() == SubmissionState.UNCONFIRMED && !isOld(submission));
  }

  private boolean isOld(Submission submission) {
    LocalDate sent = submission.sent();
    return sent != null && sent.plusDays(DAYS_OF_AN_ANSWER).isBefore(today());
  }

  private LocalDate today() {
    return LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC);
  }

  /**
   * Takes up what the server says about a publication.
   *
   * @return whether it said anything
   */
  boolean take(String id, RunCheck check) {
    if (check.state() == CheckState.UNKNOWN || check.state() == CheckState.OFFLINE) {
      return false;
    }
    scores
        .list()
        .getSubmissions()
        .find(id)
        .filter(this::isWaiting)
        .ifPresent(kept -> {
          if (kept.state() == SubmissionState.REMOVING) {
            noteRemoval(kept, check);
          } else {
            answered(kept, check).ifPresent(this::keep);
          }
        });
    return true;
  }

  /**
   * Only the checker can say that a removal is done. A status that is missing says nothing, as the
   * server drops each after some time and may lose the request before the checker has seen it.
   */
  private void noteRemoval(Submission removed, RunCheck check) {
    if (check.state() == CheckState.REMOVED) {
      scores.list().getSubmissions().forget(removed);
      scores.save();
    }
  }

  private Optional<Submission> answered(Submission submission, RunCheck check) {
    return switch (check.state()) {
      case LISTED -> Optional.of(submission.withState(SubmissionState.LISTED));
      case REFUSED -> Optional.of(refused(submission, check.reason()));
      case BEING_CHECKED, REMOVED -> stillWaiting(submission);
      case UNKNOWN, OFFLINE -> Optional.empty();
    };
  }

  private void keep(Submission submission) {
    scores.list().getSubmissions().keep(submission);
    scores.save();
  }

  private static Submission refused(Submission submission, @Nullable RefusalReason reason) {
    return submission
        .withState(SubmissionState.REFUSED)
        .withReason(reason == null ? null : reason.name());
  }

  private Optional<Submission> stillWaiting(Submission submission) {
    if (submission.state() != SubmissionState.TAKEN) {
      return Optional.empty();
    }
    if (submission.sent() == null) {
      return Optional.of(submission.withSent(today()));
    }
    return isOld(submission)
        ? Optional.of(submission.withState(SubmissionState.UNANSWERED))
        : Optional.empty();
  }
}
