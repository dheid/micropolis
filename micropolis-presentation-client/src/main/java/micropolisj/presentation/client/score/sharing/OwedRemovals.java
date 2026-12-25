package micropolisj.presentation.client.score.sharing;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.SubmissionState;
import micropolisj.presentation.client.score.keeping.KeptScores;
import org.jspecify.annotations.Nullable;

/** Asks for the removals that {@link OnePerBoard} owes the server, one after the other. */
@RequiredArgsConstructor
final class OwedRemovals {

  private final KeptScores scores;
  private final Withdrawal withdrawal;
  private final Executor ui;

  CompletionStage<@Nullable Void> ask(List<Submission> owed, int next, Runnable changed) {
    if (next >= owed.size()) {
      return CompletableFuture.completedStage(null);
    }
    // the player may have removed it meanwhile
    if (scores
        .list()
        .getSubmissions()
        .find(owed.get(next).id())
        .filter(kept -> kept.state() != SubmissionState.REMOVING)
        .isEmpty()) {
      return ask(owed, next + 1, changed);
    }
    return withdrawal
        .withdraw(owed.get(next))
        .thenComposeAsync(
            answer -> {
              changed.run();
              return ask(owed, next + 1, changed);
            },
            ui);
  }
}
