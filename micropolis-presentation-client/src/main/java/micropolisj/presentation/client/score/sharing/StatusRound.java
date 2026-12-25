package micropolisj.presentation.client.score.sharing;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.online.RefusalReason;
import micropolisj.presentation.client.score.publishing.CheckState;
import micropolisj.presentation.client.score.publishing.RunCheck;
import micropolisj.presentation.client.score.publishing.ScoreService;
import org.jspecify.annotations.Nullable;

/**
 * Asks, one after the other, what became of the publications without a final answer, and then for
 * the removals that are owed. A final answer is kept in the file, because the server forgets it
 * after 30 days. Only the thread of the user interface may use it.
 */
@RequiredArgsConstructor
final class StatusRound {

  private static final int MOST_PER_ROUND = 20;

  /** After this long without an answer none can be expected, as the server keeps one 30 days. */
  private static final int DAYS_OF_AN_ANSWER = 35;

  private final KeptScores scores;
  private final ScoreService service;
  private final Withdrawal withdrawal;
  private final Clock clock;
  private final Executor ui;

  /** The publications about which the last round got no answer. */
  private final Set<String> unasked = new HashSet<>();

  /**
   * Asks and removes.
   *
   * @param changed runs after each answer
   */
  CompletionStage<@Nullable Void> run(Runnable changed) {
    unasked.clear();
    List<Submission> waiting =
        all().stream().filter(this::isWaiting).limit(MOST_PER_ROUND).toList();
    return ask(waiting, 0, changed)
        .thenComposeAsync(nothing -> withdraw(OnePerBoard.owed(all()), 0, changed), ui);
  }

  boolean isUnasked(String id) {
    return unasked.contains(id);
  }

  private List<Submission> all() {
    return scores.list().getSubmissions().all();
  }

  private boolean isWaiting(Submission submission) {
    return submission.state() == SubmissionState.TAKEN
        || (submission.state() == SubmissionState.UNCONFIRMED && !isOld(submission));
  }

  private boolean isOld(Submission submission) {
    LocalDate sent = submission.sent();
    return sent != null && sent.plusDays(DAYS_OF_AN_ANSWER).isBefore(today());
  }

  private LocalDate today() {
    return LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC);
  }

  private CompletionStage<@Nullable Void> ask(
      List<Submission> waiting, int next, Runnable changed) {
    if (next >= waiting.size()) {
      return CompletableFuture.completedStage(null);
    }
    Submission submission = waiting.get(next);
    return service
        .status(submission.id())
        .thenComposeAsync(
            check -> {
              note(submission.id(), check);
              changed.run();
              // the others would wait for the same timeout
              int after = check.state() == CheckState.OFFLINE ? waiting.size() : next + 1;
              return ask(waiting, after, changed);
            },
            ui);
  }

  private void note(String id, RunCheck check) {
    Optional<Submission> kept = scores.list().getSubmissions().find(id).filter(this::isWaiting);
    Optional<Submission> answered =
        kept.flatMap(submission ->
            switch (check.state()) {
              case LISTED -> Optional.of(submission.withState(SubmissionState.LISTED));
              case REFUSED -> Optional.of(refused(submission, check.reason()));
              case BEING_CHECKED -> stillWaiting(submission);
              case UNKNOWN, OFFLINE -> {
                unasked.add(id);
                yield Optional.<Submission>empty();
              }
            });
    answered.ifPresent(submission -> {
      scores.list().getSubmissions().keep(submission);
      scores.save();
    });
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

  private CompletionStage<@Nullable Void> withdraw(
      List<Submission> owed, int next, Runnable changed) {
    if (next >= owed.size()) {
      return CompletableFuture.completedStage(null);
    }
    return withdrawal
        .withdraw(owed.get(next))
        .thenComposeAsync(
            taken -> {
              changed.run();
              return withdraw(owed, next + 1, changed);
            },
            ui);
  }
}
