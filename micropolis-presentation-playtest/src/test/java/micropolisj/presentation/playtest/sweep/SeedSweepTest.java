package micropolisj.presentation.playtest.sweep;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.collect.Lists;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ForkJoinTask;
import java.util.concurrent.TimeUnit;
import java.util.function.LongFunction;
import org.junit.jupiter.api.Test;

class SeedSweepTest {

  private static final SeedRange THREE = new SeedRange(1, 3);
  private static final int SEEDS = 3;
  private static final long SECOND = 2;

  private final ByteArrayOutputStream out = new ByteArrayOutputStream();

  private static SeedResult failed(long seed, String why, int exitCode) {
    return new SeedResult(SweepLine.failed(seed, why), 0, exitCode);
  }

  private static String line(long seed, String why) {
    return "{\"seed\":" + seed + ",\"error\":\"" + why + "\"}\n";
  }

  private PlayedSeeds sweep(LongFunction<SeedResult> run) {
    return new SeedSweep(Runnable::run, run).run(THREE, new PrintStream(out, true, UTF_8));
  }

  @Test
  void printsInTheOrderOfTheSeedsWhicheverRunFinishesFirst() {
    List<Runnable> waiting = new ArrayList<>();
    new SeedSweep(
            task -> {
              waiting.add(task);
              if (waiting.size() == SEEDS) {
                Lists.reverse(waiting).forEach(Runnable::run);
              }
            },
            seed -> failed(seed, "no", 0))
        .run(THREE, new PrintStream(out, true, UTF_8));

    assertThat(out.toString(UTF_8)).isEqualTo(line(1, "no") + line(2, "no") + line(3, "no"));
  }

  @Test
  void printsALineBeforeLaterRunsAreDone() {
    CompletableFuture<String> printed = new CompletableFuture<>();
    PrintStream watched =
        new PrintStream(out, true, UTF_8) {
          @Override
          public void flush() {
            super.flush();
            printed.complete("printed");
          }
        };
    new SeedSweep(
            task -> ForkJoinTask.adapt(task).fork(),
            seed ->
                failed(
                    seed,
                    seed == SECOND ? printed.orTimeout(10, TimeUnit.SECONDS).join() : "first",
                    0))
        .run(new SeedRange(1, 2), watched);

    assertThat(out.toString(UTF_8)).isEqualTo(line(1, "first") + line(2, "printed"));
  }

  @Test
  void goesOnAfterARunThatThrows() {
    sweep(seed -> {
      if (seed == SECOND) {
        throw new IllegalStateException("broken");
      }
      return failed(seed, "no", 0);
    });

    assertThat(out.toString(UTF_8))
        .isEqualTo(
            line(1, "no") + line(2, "java.lang.IllegalStateException: broken") + line(3, "no"));
  }

  @Test
  void endsWithTheWorstExitCodeOfItsRuns() {
    assertThat(sweep(seed -> failed(seed, "no", seed == SECOND ? 1 : 0)).exitCode()).isEqualTo(1);
  }

  @Test
  void takesARunThatThrowsForAnInternalError() {
    int exitCode =
        sweep(
                seed -> {
                  throw new IllegalStateException("broken");
                })
            .exitCode();

    assertThat(exitCode).isEqualTo(2);
  }
}
