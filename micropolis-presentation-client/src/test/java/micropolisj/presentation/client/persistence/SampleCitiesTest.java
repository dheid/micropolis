package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.prompt.FakePrompts;
import micropolisj.presentation.client.sample.SampleCity;
import org.junit.jupiter.api.Test;

/** Opening one of the sample cities that come with the game. */
class SampleCitiesTest {
  private static final SampleCity SAMPLE = SampleCity.BLUEBIRD;

  private final FakePrompts prompts = new FakePrompts();
  private final List<String> played = new ArrayList<>();
  private final List<String> pauses = new ArrayList<>();
  private boolean mayDiscard = true;

  private final SampleCities samples =
      new SampleCities(
          () -> new City(new Random(1)),
          action -> {
            pauses.add("paused");
            action.run();
          },
          () -> mayDiscard,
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

    assertThat(pauses).containsExactly("paused");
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

    assertThat(samples.open(prompts)).isTrue();
  }

  @Test
  void tellsThatNoSampleWasChosen() {
    assertThat(samples.open(prompts)).isFalse();
  }
}
