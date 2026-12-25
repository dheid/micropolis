package micropolisj.presentation.client.score.reading;

import com.google.common.io.ByteSource;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.online.ListContent;
import org.jspecify.annotations.Nullable;

/** The files of the lists: the copy of each and, when it is not fresh, the server. */
@RequiredArgsConstructor
final class ListShelf {

  /** A copy that is younger is not asked for again. */
  private static final Duration FRESH = Duration.ofMinutes(5);

  private final ListSource source;
  private final ListCache cache;
  private final Clock clock;

  /**
   * The file, from its copy while that is fresh, and otherwise from the server if it may be asked;
   * blocks until the answer is there.
   */
  <T extends ListContent> Shelved<T> take(ListFile<T> file, boolean ask) {
    Optional<KeptFile> kept = cache.read(file.path());
    T copy = kept.flatMap(found -> file.reader().apply(bytes(found.file()))).orElse(null);
    Instant readAt = copy == null ? null : kept.orElseThrow().readAt();
    boolean fresh = readAt != null && isFresh(readAt);
    if (fresh || !ask) {
      return new Shelved<>(copy, readAt, /* problem= */ null, /* missing= */ false, !fresh);
    }
    return answered(file, source.fetch(file.path()), copy, readAt);
  }

  /** Drops the copies of the pages of a list behind the given number of pages. */
  void dropPagesAfter(String list, int pages) {
    cache.forgetPagesAfter(list, pages);
  }

  private <T extends ListContent> Shelved<T> answered(
      ListFile<T> file, ListAnswer answer, @Nullable T copy, @Nullable Instant readAt) {
    if (answer.isMissing()) {
      // the last entry may have been removed at the wish of its player
      cache.forget(file.path(), copy == null ? null : copy.updated());
      return new Shelved<>(
          /* content= */ null,
          clock.instant(),
          /* problem= */ null,
          /* missing= */ true,
          /* due= */ false);
    }
    ByteSource received = answer.file();
    if (received == null) {
      return old(copy, readAt, answer.problem());
    }
    byte[] bytes = bytes(received);
    T latest = file.reader().apply(bytes).orElse(null);
    if (latest == null) {
      return old(copy, readAt, ListProblem.DAMAGED);
    }
    Instant newest = copy == null ? cache.droppedTime(file.path()).orElse(null) : copy.updated();
    if (newest != null && latest.updated().isBefore(newest)) {
      return old(copy, readAt, ListProblem.OUTDATED);
    }
    cache.keep(file.path(), bytes);
    return new Shelved<>(
        latest, clock.instant(), /* problem= */ null, /* missing= */ false, /* due= */ false);
  }

  private static <T extends ListContent> Shelved<T> old(
      @Nullable T copy, @Nullable Instant readAt, @Nullable ListProblem problem) {
    return new Shelved<>(copy, readAt, problem, /* missing= */ false, /* due= */ false);
  }

  private boolean isFresh(Instant readAt) {
    Duration age = Duration.between(readAt, clock.instant());
    return !age.isNegative() && age.compareTo(FRESH) < 0;
  }

  private static byte[] bytes(ByteSource file) {
    try {
      return file.read();
    } catch (IOException e) {
      // the bytes are in memory
      throw new UncheckedIOException(e);
    }
  }
}
