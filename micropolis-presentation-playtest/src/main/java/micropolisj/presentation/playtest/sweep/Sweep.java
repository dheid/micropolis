package micropolisj.presentation.playtest.sweep;

import java.io.PrintStream;
import java.util.concurrent.ForkJoinTask;
import java.util.function.LongFunction;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.protocol.Protocol;

/**
 * Prints what a script, or a second one compared with it, does with each seed, and plays as many
 * seeds at once as the processors allow. A script is given as the function that plays one seed.
 */
@RequiredArgsConstructor
public final class Sweep {

  private final SeedRange seeds;
  private final PrintStream out;

  /** Prints the city of each seed and returns the exit code. */
  public int play(LongFunction<SeedResult> script) {
    return playEach(script).exitCode();
  }

  /** Prints the city of each seed, then the summary of all, and returns the exit code. */
  public int summarize(LongFunction<SeedResult> script) {
    PlayedSeeds played = playEach(script);
    print(SweepSummary.ofOutlooks(played.lines()));
    return played.exitCode();
  }

  /**
   * Prints what the second script changes for each seed, then the summary of the differences, and
   * returns the exit code.
   */
  public int compare(LongFunction<SeedResult> first, LongFunction<SeedResult> second) {
    PlayedSeeds played = playEach(seed -> first.apply(seed).comparedWith(second.apply(seed)));
    print(SweepSummary.ofDifferences(played.lines()));
    return played.exitCode();
  }

  private void print(SweepSummary summary) {
    out.print(Protocol.JSON.writeValueAsString(summary) + "\n");
    out.flush();
  }

  private PlayedSeeds playEach(LongFunction<SeedResult> play) {
    return new SeedSweep(Sweep::fork, play).run(seeds, out);
  }

  /**
   * Runs a task in the common pool of the JDK, which works on about as many tasks at once as there
   * are processors and never keeps the program running, so there is nothing to close.
   */
  private static void fork(Runnable task) {
    ForkJoinTask.adapt(task).fork();
  }
}
