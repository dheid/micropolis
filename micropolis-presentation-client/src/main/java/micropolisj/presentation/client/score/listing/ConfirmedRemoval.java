package micropolisj.presentation.client.score.listing;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import micropolisj.presentation.client.prompt.HighscoreSpecs;
import micropolisj.presentation.client.prompt.PromptAnswers;
import micropolisj.presentation.client.prompt.PromptDialog;
import micropolisj.presentation.client.prompt.PromptSpecs;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.text.GuiStrings;
import org.jspecify.annotations.Nullable;

/** Removes a result after the player has confirmed it. */
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class ConfirmedRemoval implements ResultRemoval {

  private static final HighscoreSpecs SPECS =
      new HighscoreSpecs(new PromptSpecs(GuiStrings.STRINGS), GuiStrings.STRINGS);

  private final PromptDialog dialog;

  /** Takes the result off the list for good. */
  private final Consumer<ScoreEntry> forget;

  /** What is on the Internet, {@code null} in a game without the online part. */
  private final @Nullable PublishedResults published;

  public ConfirmedRemoval(PromptDialog dialog, Consumer<ScoreEntry> forget) {
    this(dialog, forget, /* published= */ null);
  }

  /** The removal from the kept list, which is written at once. */
  public static ConfirmedRemoval from(PromptDialog dialog, KeptScores scores) {
    return new ConfirmedRemoval(dialog, scores::remove);
  }

  /** Offers to remove a published result from the Internet too, because its key is lost else. */
  public static ConfirmedRemoval from(
      PromptDialog dialog, KeptScores scores, PublishedResults published) {
    return new ConfirmedRemoval(dialog, scores::remove, published);
  }

  @Override
  public CompletionStage<Boolean> remove(ScoreEntry entry) {
    PublishedResults online = published;
    if (online != null && online.isPublished(entry)) {
      return removePublished(entry, online);
    }
    return dialog
        .ask(SPECS.removal(HighscoreLabels.cityName(entry)))
        .thenApply(button -> {
          boolean confirmed = PromptAnswers.isConfirmed(button);
          if (confirmed) {
            forget.accept(entry);
          }
          return confirmed;
        });
  }

  private CompletionStage<Boolean> removePublished(ScoreEntry entry, PublishedResults online) {
    return dialog
        .ask(SPECS.removalOfPublished(HighscoreLabels.cityName(entry)))
        .thenCompose(button -> {
          CompletionStage<Boolean> wanted =
              switch (PromptAnswers.removalChoice(button)) {
                case BOTH -> online.remove(entry);
                case ONLY_HERE -> CompletableFuture.completedStage(true);
                case CANCEL -> CompletableFuture.completedStage(false);
              };
          return wanted.thenApply(removed -> {
            if (removed) {
              forget.accept(entry);
            }
            return removed;
          });
        });
  }
}
