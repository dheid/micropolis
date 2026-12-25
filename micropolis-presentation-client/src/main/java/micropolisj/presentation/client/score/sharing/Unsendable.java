package micropolisj.presentation.client.score.sharing;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.KeptRecords;
import micropolisj.presentation.client.score.publishing.NotSent;

/**
 * Why results cannot be published, looked up in their records and remembered until the next {@link
 * #clear()}. Only the thread of the user interface may use it.
 */
@RequiredArgsConstructor
final class Unsendable {

  private final KeptRecords records;
  private final String gameVersion;
  private final Executor ui;

  private final Map<ScoreEntry, CompletableFuture<Optional<NotSent>>> reasons = new HashMap<>();

  void clear() {
    reasons.clear();
  }

  /**
   * The reason why the result cannot be published.
   *
   * @param found runs once a reason is looked up that was not there at once
   * @return the reason, empty while it is being looked up
   */
  Optional<Optional<NotSent>> reason(ScoreEntry entry, Runnable found) {
    CompletableFuture<Optional<NotSent>> reason =
        reasons.computeIfAbsent(entry, result -> lookUp(result, found));
    return reason.isDone() ? Optional.of(reason.join()) : Optional.empty();
  }

  private CompletableFuture<Optional<NotSent>> lookUp(ScoreEntry entry, Runnable found) {
    CompletableFuture<Optional<NotSent>> looked =
        records
            .read(entry)
            .thenApply(record -> NotSent.reasonFor(entry, record, gameVersion))
            .toCompletableFuture();
    if (!looked.isDone()) {
      looked.thenRunAsync(found, ui).exceptionally(e -> null);
    }
    return looked;
  }
}
