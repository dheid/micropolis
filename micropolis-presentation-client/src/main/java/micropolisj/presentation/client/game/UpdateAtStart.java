package micropolisj.presentation.client.game;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import micropolisj.presentation.client.prompt.ReleasePrompts;
import micropolisj.presentation.client.update.StartupUpdates;
import micropolisj.presentation.client.update.UpdateResult;

/**
 * The optional check for a newer release at the start of the game: asks the player once whether to
 * allow it, then checks in the background and passes a newer release on, without ever delaying the
 * start. Offline and errors stay silent.
 */
public final class UpdateAtStart {
  private UpdateAtStart() {}

  /**
   * Runs the check as far as the player allowed it. {@code allow} gets the answer to the question,
   * to store it as a setting; {@code announce} gets a newer release on {@code eventThread}.
   */
  public static void run(
      StartupUpdates updates,
      ReleasePrompts prompts,
      Consumer<Boolean> allow,
      Executor background,
      Executor eventThread,
      Consumer<UpdateResult> announce) {
    askOnce(updates, prompts, allow)
        .thenApplyAsync(answered -> updates.newerReleaseIfDue(), background)
        .thenAcceptAsync(result -> result.ifPresent(announce), eventThread)
        .exceptionally(failure -> null);
  }

  private static CompletionStage<Boolean> askOnce(
      StartupUpdates updates, ReleasePrompts prompts, Consumer<Boolean> allow) {
    if (!updates.mustAsk()) {
      return CompletableFuture.completedStage(false);
    }
    return prompts
        .confirmStartupChecks()
        .thenApply(answer -> {
          updates.recordAnswer();
          allow.accept(answer);
          return answer;
        });
  }
}
