package micropolisj.presentation.client.forecast;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.Timeout.ThreadMode;

/** A forecast that nobody waits for any more must not keep the processor busy. */
class ToolForecastAbandonedTest {
  /** Far more than any copy lives through before the test gives up. */
  private static final int AGES = 1_000_000;

  private final ForecastTown town = new ForecastTown();

  @Test
  void stopsACopyAtItsNextStep() {
    AtomicInteger steps = new AtomicInteger();

    new CityCopy(town.moment()).advance(4, () -> steps.incrementAndGet() > 3);

    assertThat(steps).hasValue(4);
  }

  @Test
  @Timeout(value = 20, unit = TimeUnit.SECONDS, threadMode = ThreadMode.SEPARATE_THREAD)
  void doesNotBeginOnceItIsCancelled() {
    Queue<Runnable> waiting = new ArrayDeque<>();
    CompletableFuture<ForecastOutcome> answer =
        new ToolForecast(waiting::add)
            .forecast(
                town.moment(), ForecastTown.click(MicropolisTool.WIRE, ForecastTown.GAP), AGES);
    answer.cancel(false);

    assertThatCode(() -> waiting.forEach(Runnable::run)).doesNotThrowAnyException();
  }
}
