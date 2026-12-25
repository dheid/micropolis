package micropolisj.presentation.client.score.listing;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.prompt.HighscoreSpecs;
import micropolisj.presentation.client.prompt.PromptAnswers;
import micropolisj.presentation.client.prompt.PromptDialog;
import micropolisj.presentation.client.prompt.PromptSpecs;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.text.GuiStrings;

/** Takes a published result back after the player confirmed it; the local result stays. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class ConfirmedWithdrawal {

  private static final HighscoreSpecs SPECS =
      new HighscoreSpecs(new PromptSpecs(GuiStrings.STRINGS), GuiStrings.STRINGS);

  private final PromptDialog dialog;

  private final PublishedResults published;

  /** Asks the player and then the server. */
  public CompletionStage<Boolean> remove(ScoreEntry entry) {
    return dialog
        .ask(SPECS.unpublishing(HighscoreLabels.cityName(entry)))
        .thenCompose(button ->
            PromptAnswers.isConfirmed(button)
                ? published.remove(entry)
                : CompletableFuture.completedStage(false));
  }

  /** The line with which the result can be removed from another computer. */
  public Optional<String> keyLine(ScoreEntry entry) {
    return published.keyLine(entry);
  }
}
