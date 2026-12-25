package micropolisj.presentation.client.score.sharing;

import java.security.SecureRandom;
import java.time.Clock;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.listing.OnlineNote;
import micropolisj.presentation.client.score.listing.OnlineResults;
import micropolisj.presentation.client.score.profile.ScoreProfile;
import micropolisj.presentation.client.score.publishing.PublishOutcome;
import micropolisj.presentation.client.score.publishing.Publisher;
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
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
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

  private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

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
    Publisher publisher = new Publisher(scores, service, sender, new SecureRandom(), clock, ui);
    PublishQueue queue = new PublishQueue(publisher, ui);
    StatusRound statusRound =
        new StatusRound(scores, service, new Withdrawal(scores, service, ui), clock, ui);
    Unsendable unsendable = new Unsendable(scores.getRecords(), sender.gameVersion(), ui);
    return new SharedResults(
        scores,
        profile,
        sender,
        clock,
        ui,
        queue,
        statusRound,
        unsendable,
        new ResultNotes(scores, queue, statusRound, unsendable));
  }

  @Override
  public Optional<String> word(ScoreEntry entry) {
    return notes.word(entry);
  }

  @Override
  public Optional<OnlineNote> detail(ScoreEntry entry) {
    return notes.detail(entry, this::changed);
  }

  @Override
  public Runnable subscribe(Runnable listener) {
    listeners.add(listener);
    return () -> listeners.remove(listener);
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
      CompletableFuture<@Nullable Void> done = new CompletableFuture<>();
      round = done;
      scores
          .onceRead(list -> {}, ui)
          .thenComposeAsync(nothing -> statusRound.run(this::changed), ui)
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
    return queue.send(entry, this::changed);
  }

  private void changed() {
    listeners.forEach(Runnable::run);
  }
}
