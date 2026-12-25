package micropolisj.presentation.client.score.sharing;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.publishing.PublishOutcome;
import micropolisj.presentation.client.score.publishing.Publisher;
import micropolisj.presentation.client.score.publishing.Sender;
import micropolisj.presentation.client.score.publishing.ServerAnswer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Publications one after the other, as the publisher asks for; a result that is on its way already
 * is not sent again. Only the thread of the user interface may use it.
 */
@RequiredArgsConstructor
final class PublishQueue {

  private static final Logger LOG = LoggerFactory.getLogger(PublishQueue.class);

  private final Publisher publisher;

  /** The thread of the user interface. */
  private final Executor ui;

  private final Map<ScoreEntry, CompletableFuture<PublishOutcome>> sending = new HashMap<>();

  /** The publication last asked for, after which the next one starts. */
  private CompletionStage<PublishOutcome> last =
      CompletableFuture.completedStage(ServerAnswer.TAKEN);

  boolean isSending(ScoreEntry entry) {
    return sending.containsKey(entry);
  }

  /**
   * Sends the result, or joins the publication of it that is on its way.
   *
   * @param changed runs when the result starts to be on its way and when its answer is there
   */
  CompletionStage<PublishOutcome> send(ScoreEntry entry, Runnable changed) {
    CompletableFuture<PublishOutcome> running = sending.get(entry);
    if (running != null) {
      return running;
    }
    CompletableFuture<PublishOutcome> result = new CompletableFuture<>();
    // what the player saw as they pressed, however long the result has to wait
    Sender pressed = publisher.senderNow();
    CompletionStage<PublishOutcome> before = last;
    last = result;
    sending.put(entry, result);
    changed.run();
    before
        .thenComposeAsync(nothing -> publisher.publish(entry, pressed), ui)
        .exceptionally(e -> {
          LOG.warn("Cannot publish a result", e);
          return ServerAnswer.TRY_LATER;
        })
        .thenAcceptAsync(
            outcome -> {
              sending.remove(entry);
              result.complete(outcome);
              changed.run();
            },
            ui);
    return result;
  }
}
