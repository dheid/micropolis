package micropolisj.presentation.client.prompt;

import java.text.MessageFormat;
import java.util.List;
import java.util.ResourceBundle;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

/** The prompts of the highscores as {@link PromptSpec}s, with the texts of one locale. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class HighscoreSpecs {

  private final PromptSpecs specs;

  private final ResourceBundle strings;

  /** Asks before the result of the named city is taken off the list. */
  public PromptSpec removal(String cityName) {
    return specs
        .confirmation(
            strings.getString("highscore.remove.title"),
            MessageFormat.format(strings.getString("highscore.remove.query"), cityName),
            strings.getString("highscore.remove.action"))
        .withCompact(/* compact= */ true);
  }

  /** Before a published result leaves the list; cancelling is preselected. */
  public PromptSpec removalOfPublished(String cityName) {
    return new PromptSpec(
        strings.getString("highscore.remove.title"),
        MessageFormat.format(strings.getString("highscore.unpublish.both.query"), cityName),
        "",
        List.of(
            strings.getString("highscore.unpublish.both.action"),
            strings.getString("highscore.unpublish.both.here"),
            strings.getString("main.cancel")),
        2,
        2,
        PromptKind.WARNING,
        0,
        /* compact= */ true);
  }

  public PromptSpec unpublishing(String cityName) {
    return specs
        .confirmation(
            strings.getString("highscore.unpublish.title"),
            MessageFormat.format(strings.getString("highscore.unpublish.query"), cityName),
            strings.getString("highscore.unpublish.action"))
        .withCompact(/* compact= */ true);
  }

  public PromptSpec unpublishingAll(int count) {
    return specs.confirmation(
        strings.getString("highscore.unpublish.all.title"),
        MessageFormat.format(strings.getString("highscore.unpublish.all.query"), count),
        strings.getString("highscore.unpublish.all.action"));
  }
}
