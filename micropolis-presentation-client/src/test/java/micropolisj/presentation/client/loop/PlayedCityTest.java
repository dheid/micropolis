package micropolisj.presentation.client.loop;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.City;
import org.junit.jupiter.api.Test;

class PlayedCityTest {
  private final City first = new City(new Random(1));
  private final City next = new City(new Random(2));
  private final RecordingCityEvents events = new RecordingCityEvents();
  private final List<City> shown = new ArrayList<>();
  private final List<Optional<String>> names = new ArrayList<>();
  private final PlayedCity played =
      new PlayedCity(
          first,
          new SimulationLoop(
              new FakeScheduler(),
              first::getSimulation,
              first::getSettings,
              new IgnoredSimulation()),
          events,
          events,
          shown::add,
          names::add);

  @Test
  void hearsTheFirstCityOnceStarted() {
    played.start();

    first.getSettings().setGameLevel(2);

    assertThat(events.getHeard()).containsExactly("options");
  }

  @Test
  void stopsHearingTheCityItReplaced() {
    played.start();
    played.play(next);

    first.getSettings().setGameLevel(2);

    assertThat(events.getHeard()).isEmpty();
  }

  @Test
  void hearsTheCityThatIsPlayedNow() {
    played.start();
    played.play(next);

    next.getSettings().setGameLevel(2);

    assertThat(events.getHeard()).containsExactly("options");
  }

  @Test
  void hearsTheEarthquakesOfTheCityThatIsPlayedNow() {
    played.start();
    played.play(next);

    next.getDisasters().earthquake();

    assertThat(events.getHeard()).contains("earthquake");
  }

  @Test
  void showsTheCityThatIsPlayedNow() {
    played.play(next);

    assertThat(shown).containsExactly(next);
  }

  @Test
  void playsTheNewCity() {
    played.play(next);

    assertThat(played.city()).isSameAs(next);
  }

  @Test
  void describesTheCityForAProblemReport() {
    first.getBudget().setTotalFunds(700);

    assertThat(played.describe())
        .startsWith(
            "week 0, funds 700, population 0, scenario NONE, CityOptions[autoBulldoze=true");
  }

  @Test
  void showsTheNameOfTheCityFile() {
    played.named(Optional.of("Berlin"));

    assertThat(names).containsExactly(Optional.of("Berlin"));
  }
}
