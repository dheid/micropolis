package micropolisj.presentation.client.forecast;

import static com.google.common.base.Preconditions.checkArgument;

import com.google.common.base.Throwables;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.stream.LongStream;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolResult;

/**
 * Forecasts what a tool would change. It runs pairs of exact copies of the city, one of each pair
 * with the tool and one without, and reports the differences they agree on: a single pair is not
 * enough, because after the change the two copies draw different random numbers. The played city is
 * not touched, and the same checkpoint always gives the same answer.
 *
 * <p>The copies keep the settings of the city, disasters included.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class ToolForecast {
  private static final int SEEDS = 5;

  /** Runs the pairs of copies, which share nothing, so they may run side by side. */
  private final Executor executor;

  /**
   * Uses the tool with one click at the location and lets the copies live for the given weeks.
   * Blocks until all copies are done, so do not call it on the UI thread, nor on a thread of the
   * executor if that has only one, which would wait for itself.
   */
  public ForecastOutcome forecast(
      CityCheckpoint checkpoint, MicropolisTool tool, CityLocation location, int weeks) {
    checkArgument(weeks > 0, "weeks must be positive: %s", weeks);
    List<CompletableFuture<Trial>> trials =
        seedsFrom(checkpoint.randomSeed())
            .mapToObj(seed -> withSeed(checkpoint, seed))
            .map(seeded ->
                CompletableFuture.supplyAsync(() -> trial(seeded, tool, location, weeks), executor))
            .toList();
    // in the order of the seeds, whichever pair is done first
    return ForecastOutcome.from(trials.stream().map(ToolForecast::await).toList());
  }

  /** The seed of the checkpoint and further ones that follow from it. */
  private static LongStream seedsFrom(long first) {
    // not seeded with the first seed itself, whose numbers the first pair draws
    return LongStream.concat(LongStream.of(first), new Random(~first).longs(SEEDS - 1L));
  }

  private static CityCheckpoint withSeed(CityCheckpoint checkpoint, long seed) {
    return new CityCheckpoint(seed, checkpoint.values(), checkpoint.layout(), checkpoint.state());
  }

  private static Trial trial(
      CityCheckpoint checkpoint, MicropolisTool tool, CityLocation location, int weeks) {
    CityCopy changed = new CityCopy(checkpoint);
    ToolResult result = changed.use(tool, location);
    if (result != ToolResult.SUCCESS) {
      return new Trial(result, Reading.NOTHING);
    }
    CityCopy unchanged = new CityCopy(checkpoint);
    changed.advance(weeks);
    unchanged.advance(weeks);
    return new Trial(result, changed.read(location).minus(unchanged.read(location)));
  }

  private static Trial await(CompletableFuture<Trial> trial) {
    try {
      return trial.join();
    } catch (CompletionException e) {
      // hand on the failure itself, not the wrapper of the future
      Throwable cause = e.getCause();
      if (cause != null) {
        Throwables.throwIfUnchecked(cause);
      }
      throw e;
    }
  }
}
