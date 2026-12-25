package micropolisj.presentation.client.score.listing;

import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.prompt.HighscoreSpecs;
import micropolisj.presentation.client.prompt.PromptAnswers;
import micropolisj.presentation.client.prompt.PromptDialog;
import micropolisj.presentation.client.prompt.PromptSpecs;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.KeptScores;
import micropolisj.presentation.client.text.GuiStrings;

/** Removes a result after the player has confirmed it. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class ConfirmedRemoval implements ResultRemoval {

  private static final HighscoreSpecs SPECS =
      new HighscoreSpecs(new PromptSpecs(GuiStrings.STRINGS), GuiStrings.STRINGS);

  private final PromptDialog dialog;

  /** Takes the result off the list for good. */
  private final Consumer<ScoreEntry> forget;

  /** The removal from the kept list, which is written at once. */
  public static ConfirmedRemoval from(PromptDialog dialog, KeptScores scores) {
    return new ConfirmedRemoval(dialog, scores::remove);
  }

  @Override
  public CompletionStage<Boolean> remove(ScoreEntry entry) {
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
}
