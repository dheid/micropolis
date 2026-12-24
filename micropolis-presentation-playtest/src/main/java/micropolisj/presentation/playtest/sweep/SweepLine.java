package micropolisj.presentation.playtest.sweep;

import micropolisj.presentation.playtest.forecast.Outlook;
import org.jspecify.annotations.Nullable;

/**
 * The line about one seed: the city at the end of the script, how much the city of a second script
 * differs from it, or why there is neither.
 */
public record SweepLine(
    long seed, @Nullable Outlook outlook, @Nullable Outlook difference, @Nullable String error) {

  /** The line of a run that played its script. */
  public static SweepLine played(long seed, Outlook outlook) {
    return new SweepLine(seed, outlook, null, null);
  }

  /** The line of a seed that played two scripts. */
  public static SweepLine compared(long seed, Outlook difference) {
    return new SweepLine(seed, null, difference, null);
  }

  /** The line of a run without a city to show. */
  public static SweepLine failed(long seed, String why) {
    return new SweepLine(seed, null, null, why);
  }
}
