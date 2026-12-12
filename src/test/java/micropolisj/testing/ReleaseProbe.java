package micropolisj.testing;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.time.Duration;
import org.jspecify.annotations.NullMarked;

/**
 * Tells whether an object can be garbage collected once the test has dropped its own references.
 * Create the object in a helper method and return only the probe (and what may keep the object
 * alive), so that no local variable of the test retains it.
 */
@NullMarked
// asking for a collection and keeping the interrupt status is what this utility is for
@SuppressWarnings({"PMD.DoNotCallGarbageCollectionExplicitly", "PMD.DoNotUseThreads"})
public final class ReleaseProbe {
  private final ReferenceQueue<Object> queue = new ReferenceQueue<>();
  private final WeakReference<Object> reference;

  public ReleaseProbe(Object target) {
    reference = new WeakReference<>(target, queue);
  }

  public boolean isReleased() {
    return isReleased(Duration.ofSeconds(10));
  }

  /** Requests garbage collection until the object is gone or the timeout is over. */
  public boolean isReleased(Duration timeout) {
    long deadline = System.nanoTime() + timeout.toNanos();
    do {
      System.gc();
      // returns as soon as the collector has enqueued the reference, so this is no fixed sleep
      if (await(Duration.ofMillis(50))) {
        return true;
      }
    } while (System.nanoTime() < deadline);
    return reference.refersTo(null);
  }

  private boolean await(Duration wait) {
    try {
      return queue.remove(wait.toMillis()) != null;
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted while waiting for the garbage collector", e);
    }
  }
}
