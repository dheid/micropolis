package micropolisj.presentation.playtest.verify;

import java.io.UncheckedIOException;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import micropolisj.presentation.client.score.online.RefusalReason;

/**
 * Keeps a failure while one record is checked from ending the others. The checker is the last line
 * of defense against files of strangers, so whatever the check of a record throws refuses this
 * record only; a future takes it over, so that nothing generic has to be caught.
 */
final class Isolation {

  private Isolation() {}

  /**
   * The verdict of the task, run on this thread. A failure gives {@link RefusalReason#DAMAGED},
   * except a file that cannot be read, which gives none, so that the record is tried again.
   *
   * @throws VirtualMachineError if the machine cannot go on, such as without memory
   */
  static Optional<Verdict> guard(Supplier<Optional<Verdict>> task) {
    CompletableFuture<Optional<Verdict>> done = CompletableFuture.supplyAsync(task, Runnable::run);
    if (!done.isCompletedExceptionally()) {
      return done.join();
    }
    Throwable failure = done.exceptionNow();
    // a deep recursion is over once it is thrown, so only other errors of the machine end all
    if (failure instanceof VirtualMachineError error && !(error instanceof StackOverflowError)) {
      throw error;
    }
    return failure instanceof UncheckedIOException
        ? Optional.empty()
        : Optional.of(Verdict.refused(RefusalReason.DAMAGED));
  }
}
