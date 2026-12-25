package micropolisj.presentation.client.score.reading;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import lombok.RequiredArgsConstructor;

/** Asks the source only once while a file is on its way; the others take that answer. */
@RequiredArgsConstructor
final class OnceAtATime implements ListSource {

  private final ListSource source;
  private final ConcurrentMap<String, CompletableFuture<ListAnswer>> running =
      new ConcurrentHashMap<>();

  @Override
  public ListAnswer fetch(String path) {
    return answer(path).join();
  }

  /** The answer on its way, or else the one that this call gets itself before it returns. */
  CompletableFuture<ListAnswer> answer(String path) {
    CompletableFuture<ListAnswer> own = new CompletableFuture<>();
    CompletableFuture<ListAnswer> other = running.putIfAbsent(path, own);
    if (other != null) {
      return other;
    }
    try {
      own.complete(source.fetch(path));
    } finally {
      running.remove(path);
      // nobody may wait for an answer that never comes
      own.complete(ListAnswer.failed(ListProblem.UNAVAILABLE));
    }
    return own;
  }
}
