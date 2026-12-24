package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

/** The music when another city is founded or loaded during a disaster. */
class DisasterMusicOtherCityTest {
  private final DisasterStage stage = DisasterStage.playing();

  @Test
  void beginsTheMusicOfTheNewCityAtOnce() {
    stage.strike(Disaster.FIRE);

    stage.getCity().beginGame(GameMode.MODERN);

    assertThat(stage.calls()).endsWith("fadeOut PT2S", "play");
  }

  @Test
  void playsAPieceOfTheNewCity() {
    stage.strike(Disaster.FIRE);

    stage.getCity().beginGame(GameMode.MODERN);

    assertThat(stage.getCity().played())
        .hasSize(3)
        .last()
        .isIn(DisasterStage.DAY, DisasterStage.OTHER_DAY);
  }

  @Test
  void isSilentInAClassicCityWithoutMusic() {
    stage.strike(Disaster.FIRE);

    stage.getCity().beginGame(GameMode.CLASSIC);

    assertThat(stage.calls()).endsWith("fadeOut PT2S");
  }

  @Test
  void looksForNoDangerInTheNewCity() {
    stage.strike(Disaster.FIRE);

    stage.getCity().beginGame(GameMode.MODERN);

    assertThat(stage.timers()).isZero();
  }

  @Test
  void keepsNoCityThatWasReplacedDuringADisaster() {
    ReleaseProbe replaced = strikeCityThenShowAnother();

    assertThat(replaced.isReleased()).isTrue();
  }

  private ReleaseProbe strikeCityThenShowAnother() {
    City city = new City(new Random(1));
    stage.getCity().setCity(city);
    stage.getCity().play();
    stage.strike(Disaster.FIRE);
    stage.getCity().beginGame(GameMode.MODERN);
    return new ReleaseProbe(city);
  }
}
