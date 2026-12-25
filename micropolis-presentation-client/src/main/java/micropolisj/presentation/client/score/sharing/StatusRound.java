package micropolisj.presentation.client.score.sharing;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.publishing.CheckState;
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

  private final KeptScores scores;
  private final ScoreService service;
  private final OwedRemovals owedRemovals;
  private final StatusAnswers answers;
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
        all().stream().filter(answers::isWaiting).limit(MOST_PER_ROUND).toList();
    return ask(waiting, 0, changed)
        .thenComposeAsync(nothing -> owedRemovals.ask(OnePerBoard.owed(all()), 0, changed), ui);
  }

  boolean isUnasked(String id) {
    return unasked.contains(id);
  }

  private List<Submission> all() {
    return scores.list().getSubmissions().all();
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
              if (!answers.take(submission.id(), check)) {
                unasked.add(submission.id());
              }
              changed.run();
              // the others would wait for the same timeout
              int after = check.state() == CheckState.OFFLINE ? waiting.size() : next + 1;
              return ask(waiting, after, changed);
            },
            ui);
  }
}
