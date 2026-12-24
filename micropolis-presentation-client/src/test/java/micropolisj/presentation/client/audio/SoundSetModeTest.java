package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class SoundSetModeTest {
  private final City city = new City(new Random(1));

  @Test
  void playsAClassicCityWithTheClassicSet() {
    assertThat(SoundSet.forCity(city.getSettings().getOptions())).isEqualTo(SoundSet.classic());
  }

  @Test
  void playsAModernCityWithTheModernSet() {
    city.getSettings().setMode(GameMode.MODERN);

    assertThat(SoundSet.forCity(city.getSettings().getOptions())).isEqualTo(SoundSet.modern());
  }
}
