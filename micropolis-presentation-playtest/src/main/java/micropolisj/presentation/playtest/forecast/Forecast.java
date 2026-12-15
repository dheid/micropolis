package micropolisj.presentation.playtest.forecast;

import org.jspecify.annotations.Nullable;

/**
 * What an action changes: the city after the steps, once without and once with the action, and how
 * the second differs from the first.
 */
public record Forecast(
    @Nullable String outcome, int steps, Outlook without, Outlook with, Outlook difference) {

  /** The forecast of an action that had the given outcome. */
  public static Forecast comparing(
      @Nullable String outcome, int steps, Outlook without, Outlook with) {
    return new Forecast(outcome, steps, without, with, with.minus(without));
  }
}
