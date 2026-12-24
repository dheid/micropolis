package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** The loop tells whether a question to the player is open. */
class OpenQuestionsTest {
  private final City city = new City(new Random(1));
  private final SimulationLoop loop =
      new SimulationLoop(
          new FakeScheduler(),
          city::getSimulation,
          city::getSettings,
          new RecordingSimulationListener());
  private final CompletableFuture<String> answer = new CompletableFuture<>();
  private final List<Boolean> told = new ArrayList<>();

  @BeforeEach
  void listen() {
    loop.getQuestions().setListener(told::add);
  }

  @Test
  void tellsThatAQuestionIsOpen() {
    loop.pausedUntil(() -> answer);

    assertThat(told).containsExactly(true);
  }

  @Test
  void tellsThatItIsAnswered() {
    loop.pausedUntil(() -> answer);
    answer.complete("yes");

    assertThat(told).containsExactly(true, false);
  }

  @Test
  void countsAQuestionOutOfAnotherAsOne() {
    loop.pausedUntil(() -> answer);
    loop.pausedUntil(() -> CompletableFuture.completedStage("inner"));

    assertThat(told).containsExactly(true);
  }

  @Test
  void isNotLeftOpenByAQuestionThatFailsAtOnce() {
    Throwable failure =
        catchThrowable(() ->
            loop.pausedUntil(() -> {
              throw new IllegalStateException("no dialog");
            }));

    assertThat(told).as("told after %s", failure).containsExactly(true, false);
  }
}
