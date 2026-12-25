package micropolisj.presentation.client.prompt;

import java.text.MessageFormat;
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
    return specs.confirmation(
        strings.getString("highscore.remove.title"),
        MessageFormat.format(strings.getString("highscore.remove.query"), cityName),
        strings.getString("highscore.remove.action"));
  }
}
