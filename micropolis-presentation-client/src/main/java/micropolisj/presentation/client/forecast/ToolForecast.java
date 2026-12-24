package micropolisj.presentation.client.forecast;

import static com.google.common.base.Preconditions.checkArgument;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.stream.LongStream;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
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
public final class ToolForecast implements Forecaster {
  private static final int SEEDS = 5;

  /** Runs the pairs of copies, which share nothing, so they may run side by side. */
  private final Executor executor;

  /**
   * Repeats the placement and lets the copies live for the given weeks. A pair whose answer was
   * cancelled stops with its next step, and one that has not begun does not begin.
   */
  @Override
  public CompletableFuture<ForecastOutcome> forecast(
      CityCheckpoint checkpoint, Placement placement, int weeks) {
    checkArgument(weeks > 0, "weeks must be positive: %s", weeks);
    CompletableFuture<ForecastOutcome> answer = new CompletableFuture<>();
    List<CompletableFuture<Trial>> trials =
        seedsFrom(checkpoint.randomSeed())
            .mapToObj(seed -> withSeed(checkpoint, seed))
            .map(seeded ->
                CompletableFuture.supplyAsync(
                    () -> trial(seeded, placement, weeks, answer::isCancelled), executor))
            .toList();
    CompletionStage<ForecastOutcome> all =
        CompletableFuture.allOf(trials.toArray(CompletableFuture<?>[]::new))
            // in the order of the seeds, whichever pair is done first
            .thenApply(done ->
                ForecastOutcome.from(trials.stream().map(CompletableFuture::join).toList()));
    all.whenComplete((outcome, failure) -> {
      if (failure == null) {
        answer.complete(outcome);
      } else {
        answer.completeExceptionally(failure);
      }
    });
    return answer;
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
      CityCheckpoint checkpoint, Placement placement, int weeks, BooleanSupplier abandoned) {
    if (abandoned.getAsBoolean()) {
      return Trial.ABANDONED;
    }
    CityCopy changed = new CityCopy(checkpoint);
    ToolResult result = changed.use(placement);
    if (result != ToolResult.SUCCESS) {
      return new Trial(result, Reading.NOTHING);
    }
    CityCopy unchanged = new CityCopy(checkpoint);
    changed.advance(weeks, abandoned);
    unchanged.advance(weeks, abandoned);
    return new Trial(
        result, changed.read(placement.start()).minus(unchanged.read(placement.start())));
  }
}
