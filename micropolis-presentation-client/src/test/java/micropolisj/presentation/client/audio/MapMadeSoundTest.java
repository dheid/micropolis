package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The machine that rattles while a new map is made. */
class MapMadeSoundTest {
  private final NewSoundsFixture fixture = new NewSoundsFixture();

  private void makeMap(GameMode mode) {
    new MapMadeSound(fixture.getSounds(), () -> mode).run();
  }

  @Test
  void isHeardForAModernCity() {
    makeMap(GameMode.MODERN);

    assertThat(fixture.played()).containsExactly("map-made");
  }

  @Test
  void followsTheModeOfTheNewCityNotOfThePlayedOne() {
    fixture.getSet().set(SoundSet.classic());
    makeMap(GameMode.MODERN);

    assertThat(fixture.played()).containsExactly("map-made");
  }

  @Test
  void isSilentForAClassicCity() {
    makeMap(GameMode.CLASSIC);

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void isSilentWhileTheSoundsAreOff() {
    fixture.getEnabled().set(false);
    makeMap(GameMode.MODERN);

    assertThat(fixture.played()).isEmpty();
  }
}
