package micropolisj.presentation.client.evaluation;

import java.text.MessageFormat;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.function.BooleanSupplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.evaluation.ScoreLoss;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedBundle;

/**
 * What else costs the city the most points besides the problems the citizens name (#1382), as one
 * line of the evaluation of the modern mode.
 */
@RequiredArgsConstructor
public final class ScoreLossLine {
  private static final ResourceBundle CITY_STRINGS = new LocalizedBundle("strings.CityStrings");

  private final BooleanSupplier modern;

  /** A line that is never shown, as in the classic mode. */
  public static ScoreLossLine hidden() {
    return new ScoreLossLine(() -> false);
  }

  /** The line for the loss, empty in the classic mode and if nothing is worth telling. */
  Optional<String> getText(ScoreLoss loss) {
    if (loss == ScoreLoss.NONE || !modern.getAsBoolean()) {
      return Optional.empty();
    }
    String cause = CITY_STRINGS.getString("score_loss." + loss.name());
    String pattern = GuiStrings.STRINGS.getString("evaluation.score_loss");
    return Optional.of(MessageFormat.format(pattern, cause));
  }
}
