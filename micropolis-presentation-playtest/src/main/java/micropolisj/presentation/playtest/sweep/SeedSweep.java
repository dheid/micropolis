package micropolisj.presentation.playtest.sweep;

import com.google.common.base.Throwables;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.function.LongFunction;
import java.util.stream.LongStream;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.protocol.Protocol;

/**
 * Plays the seeds of a range and prints their lines. The runs share nothing, so they may run side
 * by side; the lines still come in the order of the seeds, so the output does not depend on it.
 */
@RequiredArgsConstructor
public final class SeedSweep {

  /** The exit code of a run that failed outside of its session, as the one of a tester failure. */
  private static final int RUN_FAILED = 2;

  /** Runs the seeds; it has to be another thread than the caller's if it has only one. */
  private final Executor executor;

  private final LongFunction<SeedResult> play;

  /**
   * Prints each line as soon as all earlier ones are printed, and returns them with the worst exit
   * code of the runs.
   */
  public PlayedSeeds run(SeedRange seeds, PrintStream out) {
    List<CompletableFuture<SeedResult>> runs =
        LongStream.rangeClosed(seeds.from(), seeds.to()).mapToObj(this::start).toList();
    List<SweepLine> lines = new ArrayList<>();
    int worst = 0;
    for (CompletableFuture<SeedResult> running : runs) {
      SeedResult result = running.join();
      out.print(Protocol.JSON.writeValueAsString(result.line()) + "\n");
      out.flush();
      lines.add(result.line());
      worst = Math.max(worst, result.exitCode());
    }
    return new PlayedSeeds(lines, worst);
  }

  private CompletableFuture<SeedResult> start(long seed) {
    return CompletableFuture.supplyAsync(() -> play.apply(seed), executor)
        .exceptionally(failure -> failed(seed, failure));
  }

  /** A run that throws must not end the sweep. */
  private static SeedResult failed(long seed, Throwable failure) {
    Throwable cause =
        failure instanceof CompletionException ? Throwables.getRootCause(failure) : failure;
    return new SeedResult(SweepLine.failed(seed, Protocol.limit(cause.toString())), 0, RUN_FAILED);
  }
}
