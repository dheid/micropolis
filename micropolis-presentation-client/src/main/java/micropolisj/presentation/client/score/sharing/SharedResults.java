package micropolisj.presentation.client.score.sharing;

import java.time.Clock;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.listing.OnlineNote;
import micropolisj.presentation.client.score.listing.OnlineResults;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.score.publishing.PublishOutcome;
import micropolisj.presentation.client.score.publishing.ScoreService;
import micropolisj.presentation.client.score.publishing.Sender;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * What the game knows of its published results, one for the whole game. It asks the server nothing
 * by itself: only {@link #refresh()} and a publication do. Only the thread of the user interface
 * may use it.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class SharedResults implements OnlineResults {

  private static final Logger LOG = LoggerFactory.getLogger(SharedResults.class);

  private final KeptScores scores;
  private final ScoreProfile profile;
  private final Sender sender;
  private final Clock clock;
  private final Executor ui;
  private final PublishQueue queue;
  private final StatusRound statusRound;
  private final Unsendable unsendable;
  private final ResultNotes notes;

  /** Takes published results back. */
  @Getter private final Unpublishing unpublishing;

  private final ChangeListeners changes;

  private CompletableFuture<@Nullable Void> round = CompletableFuture.completedFuture(null);

  /**
   * The published results of the game.
   *
   * @param sender who publishes, with the profile
   * @param ui the thread of the user interface
   */
  public static SharedResults create(
      KeptScores scores,
      ScoreService service,
      ScoreProfile profile,
      Sender sender,
      Clock clock,
      Executor ui) {
    return SharingParts.assemble(scores, service, profile, sender, clock, ui);
  }

  @Override
  public Optional<String> word(ScoreEntry entry) {
    return notes.word(entry);
  }

  @Override
  public Optional<OnlineNote> detail(ScoreEntry entry) {
    return notes.detail(entry, changes);
  }

  @Override
  public Runnable subscribe(Runnable listener) {
    return changes.subscribe(listener);
  }

  /**
   * Asks what became of the publications without a final answer, as the window of the highscores
   * opens; a game without any sends no request.
   *
   * @return completes once every answer is taken up
   */
  public CompletionStage<@Nullable Void> refresh() {
    if (round.isDone()) {
      unsendable.clear();
      unpublishing.clear();
      CompletableFuture<@Nullable Void> done = new CompletableFuture<>();
      round = done;
      scores
          .onceRead(list -> {}, ui)
          .thenComposeAsync(nothing -> statusRound.run(changes), ui)
          .whenComplete((nothing, failure) -> {
            if (failure != null) {
              LOG.warn("Cannot ask about the published results", failure);
            }
            done.complete(null);
          })
          .exceptionally(e -> null);
    }
    return round.minimalCompletionStage();
  }

  /** The dialog that publishes the result. */
  public PublishModel publishing(ScoreEntry entry) {
    return new PublishModel(entry, this, profile, sender, clock);
  }

  boolean isSending(ScoreEntry entry) {
    return queue.isSending(entry);
  }

  CompletionStage<PublishOutcome> send(ScoreEntry entry) {
    return queue.send(entry, changes);
  }
}
