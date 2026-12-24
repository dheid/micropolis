package micropolisj.presentation.client.forecast;

import java.util.concurrent.CompletableFuture;
import micropolisj.gameplay.checkpoint.CityCheckpoint;

/** Finds out what a placement would change, away from the thread that asks. */
@FunctionalInterface
public interface Forecaster {

  /**
   * Starts to forecast the given weeks after the placement and returns at once. Cancelling the
   * answer stops the work soon.
   */
  CompletableFuture<ForecastOutcome> forecast(
      CityCheckpoint checkpoint, Placement placement, int weeks);
}
