package micropolisj.presentation.playtest.sweep;

import micropolisj.presentation.playtest.forecast.Outlook;
import org.jspecify.annotations.Nullable;

/** The line about one seed: the city at the end of the script, or why there is none. */
public record SweepLine(long seed, @Nullable Outlook outlook, @Nullable String error) {

  /** The line of a run without a city to show. */
  public static SweepLine failed(long seed, String why) {
    return new SweepLine(seed, null, why);
  }
}
