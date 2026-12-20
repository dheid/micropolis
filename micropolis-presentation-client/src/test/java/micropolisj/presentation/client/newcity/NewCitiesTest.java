package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class NewCitiesTest {

  @Test
  void createsCitiesInTheModeOfNewCities() {
    NewCities cities = new NewCities(() -> new City(new Random(1)), () -> GameMode.MODERN);

    assertThat(cities.get().getSettings().getOptions().mode()).isEqualTo(GameMode.MODERN);
  }
}
