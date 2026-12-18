package micropolisj.presentation.client.persistence;

import static java.util.concurrent.CompletableFuture.completedStage;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.prompt.FakePrompts;
import micropolisj.presentation.client.sample.SampleCity;
import org.junit.jupiter.api.Test;

/** Opening one of the sample cities that come with the game. */
class SampleCitiesTest {
  private static final SampleCity SAMPLE = SampleCity.BLUEBIRD;

  private final FakePrompts prompts = new FakePrompts();
  private final List<String> played = new ArrayList<>();
  private final RunningPause pause = new RunningPause();
  private boolean mayDiscard = true;

  private final SampleCities samples =
      new SampleCities(
          () -> new City(new Random(1)),
          pause,
          () -> completedStage(mayDiscard),
          (city, title) -> played.add(title),
          prompts);

  @Test
  void playsTheChosenSample() {
    prompts.setSampleToOpen(Optional.of(SAMPLE));
    samples.load();

    assertThat(played).containsExactly(SAMPLE.getTitle());
  }

  @Test
  void asksForASampleOnlyWhileThePlayIsPaused() {
    samples.load();

    assertThat(pause.getEvents()).containsExactly(RunningPause.PAUSED, RunningPause.RESUMED);
  }

  @Test
  void keepsTheGamePausedUntilThePlayerHasChosen() {
    prompts.setAnswered(new CompletableFuture<>());

    samples.load();

    assertThat(pause.getEvents()).containsExactly(RunningPause.PAUSED);
  }

  @Test
  void playsNothingBeforeThePlayerHasChosen() {
    prompts.setSampleToOpen(Optional.of(SAMPLE));
    prompts.setAnswered(new CompletableFuture<>());

    samples.load();

    assertThat(played).isEmpty();
  }

  @Test
  void keepsTheCityThePlayerDoesNotWantToDiscard() {
    mayDiscard = false;
    prompts.setSampleToOpen(Optional.of(SAMPLE));
    samples.load();

    assertThat(played).isEmpty();
  }

  @Test
  void tellsThatASampleWasOpened() {
    prompts.setSampleToOpen(Optional.of(SAMPLE));

    assertThat(samples.open(prompts)).isCompletedWithValue(true);
  }

  @Test
  void tellsThatNoSampleWasChosen() {
    assertThat(samples.open(prompts)).isCompletedWithValue(false);
  }
}
