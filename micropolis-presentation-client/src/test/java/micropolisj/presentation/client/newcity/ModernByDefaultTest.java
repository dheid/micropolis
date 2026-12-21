package micropolisj.presentation.client.newcity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.sample.SampleCity;
import micropolisj.presentation.client.scenario.ShippedScenario;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.Test;

/** A player who has not chosen a mode plays the cities of the game in the modern mode. */
class ModernByDefaultTest {

  private static City cityOfNewCities(GameMode mode) {
    return new NewCities(() -> new City(new Random(1)), () -> mode).get();
  }

  private static City cityWithTheDefaultOptions() {
    return cityOfNewCities(GameOptions.defaults().newCityMode());
  }

  @Test
  void aNewCityStartsModern() {
    assertThat(cityWithTheDefaultOptions().getSettings().getOptions().mode())
        .isEqualTo(GameMode.MODERN);
  }

  @Test
  void aScenarioStartsModern() {
    City city = cityWithTheDefaultOptions();

    ShippedScenario.startIn(city.getStorage(), Scenario.DULLSVILLE);

    assertThat(city.getSettings().getOptions().mode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void aSampleCityOpensModern() {
    City city = cityWithTheDefaultOptions();

    SampleCity.KOBE.loadInto(city.getStorage());

    assertThat(city.getSettings().getOptions().mode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void aSampleCityKeepsTheClassicRules() {
    City city = cityWithTheDefaultOptions();

    SampleCity.KOBE.loadInto(city.getStorage());

    assertThat(city.getSettings().getOptions().rules()).isEmpty();
  }

  @Test
  void aScenarioKeepsTheClassicRules() {
    City city = cityWithTheDefaultOptions();

    ShippedScenario.startIn(city.getStorage(), Scenario.DULLSVILLE);

    assertThat(city.getSettings().getOptions().rules()).isEmpty();
  }

  @Test
  void aScenarioStartsModernForAPlayerOfTheClassicMode() {
    City city = cityOfNewCities(GameMode.CLASSIC);

    ShippedScenario.startIn(city.getStorage(), Scenario.DULLSVILLE);

    assertThat(city.getSettings().getOptions().mode()).isEqualTo(GameMode.MODERN);
  }

  @Test
  void aSampleCityStoresNoModeAndOpensModernForAPlayerOfTheClassicMode() {
    City city = cityOfNewCities(GameMode.CLASSIC);

    SampleCity.KOBE.loadInto(city.getStorage());

    assertThat(city.getSettings().getOptions().mode()).isEqualTo(GameMode.MODERN);
  }
}
