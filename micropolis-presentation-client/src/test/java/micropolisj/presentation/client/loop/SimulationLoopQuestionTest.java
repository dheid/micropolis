package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

/** The simulation halts while the player is asked something, until the answer arrives. */
class SimulationLoopQuestionTest {
  private static final String YES = "yes";

  private final City city = new City(new Random(1));
  private final SimulationLoop loop =
      new SimulationLoop(
          new FakeScheduler(),
          city::getSimulation,
          city::getSettings,
          new RecordingSimulationListener());
  private final CompletableFuture<String> answer = new CompletableFuture<>();

  @Test
  void staysHaltedUntilTheAnswerArrives() {
    loop.start();
    loop.pausedUntil(() -> answer);

    assertThat(loop.isRunning()).isFalse();
  }

  @Test
  void resumesWhenTheAnswerArrives() {
    loop.start();
    loop.pausedUntil(() -> answer);
    answer.complete(YES);

    assertThat(loop.isRunning()).isTrue();
  }

  @Test
  void resumesWhenTheQuestionFailsLater() {
    loop.start();
    loop.pausedUntil(() -> answer);
    answer.completeExceptionally(new IllegalStateException("closed"));

    assertThat(loop.isRunning()).isTrue();
  }

  @Test
  void resumesWhenTheQuestionFailsAtOnce() {
    loop.start();
    Throwable failure =
        catchThrowable(() ->
            loop.pausedUntil(() -> {
              throw new IllegalStateException("no dialog");
            }));

    assertThat(loop.isRunning()).as("running after %s", failure).isTrue();
  }

  @Test
  void passesTheAnswerOn() {
    CompletionStage<String> passed = loop.pausedUntil(() -> answer);
    answer.complete(YES);

    assertThat(passed).isCompletedWithValue(YES);
  }

  @Test
  void runsAgainBeforeTheAnswerIsUsed() {
    loop.start();
    CompletionStage<Boolean> runningWhenUsed =
        loop.pausedUntil(() -> answer).thenApply(given -> loop.isRunning());
    answer.complete(YES);

    assertThat(runningWhenUsed).isCompletedWithValue(true);
  }

  @Test
  void staysStoppedAfterTheAnswerIfItWasStopped() {
    loop.pausedUntil(() -> answer);
    answer.complete("no");

    assertThat(loop.isRunning()).isFalse();
  }
}
