package micropolisj.presentation.client.score.sharing;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.prompt.PromptDialog;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.Submission;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.score.listing.PublishedResults;
import micropolisj.presentation.client.score.publishing.ServerAnswer;

/**
 * Takes published results back when the player says so, one request after the other. Only the
 * thread of the user interface may use it.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public final class Unpublishing implements PublishedResults {

  /** After this long a removal that is still to be seen may be asked for again. */
  private static final int DAYS_BEFORE_ASKING_AGAIN = 35;

  private final KeptScores scores;
  private final Withdrawal withdrawal;
  private final Clock clock;
  private final Executor ui;
  private final ChangeListeners changes;

  /** Why the last request about a result failed. */
  private final Map<ScoreEntry, ServerAnswer> failures = new HashMap<>();

  @Getter(AccessLevel.PACKAGE)
  private boolean busy;

  @Override
  public boolean isPublished(ScoreEntry entry) {
    return !removableOf(entry).isEmpty();
  }

  @Override
  public CompletionStage<Boolean> remove(ScoreEntry entry) {
    List<Submission> wanted = removableOf(entry);
    if (busy) {
      return CompletableFuture.completedStage(false);
    }
    failures.remove(entry);
    return inTurn(
            wanted,
            answers ->
                answers.stream()
                    .filter(answer -> answer != ServerAnswer.TAKEN)
                    .findFirst()
                    .ifPresent(answer -> failures.put(entry, answer)))
        .thenApply(answers ->
            answers.size() == wanted.size()
                && answers.stream().allMatch(answer -> answer == ServerAnswer.TAKEN));
  }

  @Override
  public Optional<String> keyLine(ScoreEntry entry) {
    return removableOf(entry).stream()
        .findFirst()
        .map(submission ->
            SharingTexts.text(
                "highscore.unpublish.key.line", submission.id(), submission.deletionKey()));
  }

  /** The row of the settings that removes all of them. */
  public RemoveAllModel removalOfAll(PromptDialog dialog) {
    return new RemoveAllModel(this, scores, dialog, ui, changes);
  }

  /** Every publication that can be removed now. */
  List<Submission> removable() {
    return scores.list().getSubmissions().all().stream().filter(this::isRemovable).toList();
  }

  /**
   * Removes the publications one after the other. Without a connection the others are not tried,
   * because they would wait for the same timeout.
   *
   * @return the answers, one for each that was tried
   */
  CompletionStage<List<ServerAnswer>> inTurn(
      List<Submission> wanted, Consumer<List<ServerAnswer>> noted) {
    busy = true;
    changes.run();
    return step(wanted, new ArrayList<>())
        .whenComplete((answers, failure) -> {
          busy = false;
          if (answers != null) {
            noted.accept(answers);
          }
          changes.run();
        });
  }

  private CompletionStage<List<ServerAnswer>> step(
      List<Submission> wanted, List<ServerAnswer> answers) {
    if (answers.size() >= wanted.size() || answers.contains(ServerAnswer.OFFLINE)) {
      return CompletableFuture.completedStage(answers);
    }
    return withdrawal
        .withdraw(wanted.get(answers.size()))
        .thenComposeAsync(
            answer -> {
              answers.add(answer);
              return step(wanted, answers);
            },
            ui);
  }

  /** Why the last removal of the result failed. */
  Optional<ServerAnswer> failure(ScoreEntry entry) {
    return Optional.ofNullable(failures.get(entry));
  }

  /** Forgets the failures, as the window opens anew. */
  void clear() {
    failures.clear();
  }

  private List<Submission> removableOf(ScoreEntry entry) {
    return scores.list().getSubmissions().allOf(entry).stream().filter(this::isRemovable).toList();
  }

  boolean isRemovable(Submission submission) {
    return switch (submission.state()) {
      case UNCONFIRMED, TAKEN, LISTED, UNANSWERED -> true;
      case REFUSED -> false;
      case REMOVING -> isOld(submission);
    };
  }

  private boolean isOld(Submission submission) {
    LocalDate sent = submission.sent();
    return sent != null
        && sent.plusDays(DAYS_BEFORE_ASKING_AGAIN)
            .isBefore(LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC));
  }
}
