package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class MusicReleaseTest {
  private final MusicStage stage = new MusicStage("village-day");

  @Test
  void keepsNoCityThatWasReplaced() {
    ReleaseProbe replaced = showCityThenAnother();

    assertThat(replaced.isReleased()).isTrue();
  }

  private ReleaseProbe showCityThenAnother() {
    City city = new City(new Random(1));
    stage.setCity(city);
    stage.play();
    stage.getMusic().follow(/* paused= */ false, /* waitingOutOfSight= */ false);
    stage.setCity(new City(new Random(1)));
    stage.play();
    return new ReleaseProbe(city);
  }
}
