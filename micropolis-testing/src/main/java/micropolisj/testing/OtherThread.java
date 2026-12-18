package micropolisj.testing;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Supplier;
import org.jspecify.annotations.NullMarked;

/**
 * Runs a task on a new thread and waits for it, for tests that draw on another thread than the one
 * that drew first: Compose keeps its snapshot observers per thread, and the test classes of a JVM
 * run on several threads, so thread-bound state would show up only now and then.
 */
@NullMarked
public final class OtherThread {
  private OtherThread() {}

  /** The result of {@code task}, run on a new thread; what it throws is thrown wrapped. */
  // the rule is about J2EE web applications; a new thread is what this fixture is for
  @SuppressWarnings("PMD.DoNotUseThreads")
  public static <T> T call(Supplier<T> task) {
    try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
      return CompletableFuture.supplyAsync(task, executor).join();
    }
  }
}
