package micropolisj.presentation.playtest.sweep;

import micropolisj.presentation.playtest.forecast.Outlook;

/**
 * What one run leaves behind, so that its city can be let go: the line to print, the simulation
 * steps it took and the exit code a single session would have ended with.
 */
public record SeedResult(SweepLine line, int steps, int exitCode) {

  /**
   * How much more or less the city of the second script has with the same seed. Only two cities of
   * the same age compare, so a run that failed or ended at another step leaves an error instead.
   */
  public SeedResult comparedWith(SeedResult second) {
    return new SeedResult(
        difference(second), Math.max(steps, second.steps), Math.max(exitCode, second.exitCode));
  }

  private SweepLine difference(SeedResult second) {
    long seed = line.seed();
    Outlook before = line.outlook();
    if (before == null) {
      return SweepLine.failed(seed, "first script: " + line.error());
    }
    Outlook after = second.line.outlook();
    if (after == null) {
      return SweepLine.failed(seed, "second script: " + second.line.error());
    }
    if (steps != second.steps) {
      return SweepLine.failed(
          seed,
          "first script ended after " + steps + " steps, second script after " + second.steps);
    }
    return SweepLine.compared(seed, after.minus(before));
  }
}
