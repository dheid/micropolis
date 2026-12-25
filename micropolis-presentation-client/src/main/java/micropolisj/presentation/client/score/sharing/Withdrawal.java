package micropolisj.presentation.client.score.sharing;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.publishing.ScoreService;
import micropolisj.presentation.client.score.publishing.ServerAnswer;

/**
 * Takes a published run back, whether it is in a list or still waits, for the player and for {@link
 * OnePerBoard}. Only the thread of the user interface may use it.
 */
@RequiredArgsConstructor
final class Withdrawal {

  private final KeptScores scores;
  private final ScoreService service;
  private final Clock clock;

  /** The thread of the user interface, which alone uses the list. */
  private final Executor ui;

  /**
   * Asks the server to remove the run. Once the request is taken, the publication is kept as being
   * removed, with its key, until the status of the run is gone.
   *
   * @return the answer of the server; any other than taken changes nothing
   */
  CompletionStage<ServerAnswer> withdraw(Submission submission) {
    return service
        .delete(submission.id(), submission.deletionKey())
        .thenApplyAsync(answer -> note(answer, submission.id()), ui);
  }

  private ServerAnswer note(ServerAnswer answer, String id) {
    if (answer == ServerAnswer.TAKEN) {
      scores
          .list()
          .getSubmissions()
          .find(id)
          .ifPresent(kept -> {
            LocalDate today = LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC);
            scores
                .list()
                .getSubmissions()
                .keep(kept.withState(SubmissionState.REMOVING).withSent(today));
            scores.save();
          });
    }
    return answer;
  }
}
