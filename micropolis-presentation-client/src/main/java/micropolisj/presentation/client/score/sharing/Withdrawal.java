package micropolisj.presentation.client.score.sharing;

import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.publishing.ScoreService;
import micropolisj.presentation.client.score.publishing.ServerAnswer;

/**
 * Takes a published run back, whether it is in a list or still waits. Only the thread of the user
 * interface may use it.
 */
@RequiredArgsConstructor
public final class Withdrawal {

  private final KeptScores scores;
  private final ScoreService service;

  /** The thread of the user interface, which alone uses the list. */
  private final Executor ui;

  /**
   * Asks the server to remove the run and forgets the publication once the request is taken.
   *
   * @return whether it was taken; if not, the key stays for another attempt
   */
  public CompletionStage<Boolean> withdraw(Submission submission) {
    return service
        .delete(submission.id(), submission.deletionKey())
        .thenApplyAsync(answer -> note(answer, submission), ui);
  }

  private boolean note(ServerAnswer answer, Submission submission) {
    boolean taken = answer == ServerAnswer.TAKEN;
    if (taken) {
      scores.list().getSubmissions().forget(submission);
      scores.save();
    }
    return taken;
  }
}
