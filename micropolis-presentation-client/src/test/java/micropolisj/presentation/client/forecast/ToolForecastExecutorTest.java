package micropolisj.presentation.client.forecast;

import static micropolisj.presentation.client.forecast.ForecastTown.GAP;
import static micropolisj.presentation.client.forecast.ForecastTown.forecast;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.google.common.primitives.ImmutableIntArray;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The copies may run on several threads. */
class ToolForecastExecutorTest {
  private static final int WEEKS = 12;

  /** The pool of the JDK, whose threads run the copies side by side. */
  private static final Executor POOL = new CompletableFuture<>().defaultExecutor();

  private static ForecastOutcome wire(Executor executor, CityCheckpoint checkpoint) {
    return forecast(executor, checkpoint, MicropolisTool.WIRE, GAP, WEEKS);
  }

  /** A checkpoint that no copy can be restored from. */
  private static CityCheckpoint damaged() {
    CityCheckpoint good = new ForecastTown().moment();
    int[] state = new int[good.state().length() + 1];
    System.arraycopy(good.state().toArray(), 0, state, 0, good.state().length());
    return new CityCheckpoint(
        good.randomSeed(), good.values(), good.layout(), ImmutableIntArray.copyOf(state));
  }

  @Test
  void findsTheSameWithAPoolAsOnOneThread() {
    CityCheckpoint checkpoint = new ForecastTown().moment();

    assertThat(wire(POOL, checkpoint)).isEqualTo(wire(Runnable::run, checkpoint));
  }

  @Test
  void passesOnWhatMadeACopyFail() {
    CityCheckpoint checkpoint = damaged();

    assertThatExceptionOfType(CompletionException.class)
        .isThrownBy(() -> wire(POOL, checkpoint))
        .havingCause()
        .isInstanceOf(IllegalArgumentException.class)
        .withMessage("the checkpoint holds more than the city");
  }
}
