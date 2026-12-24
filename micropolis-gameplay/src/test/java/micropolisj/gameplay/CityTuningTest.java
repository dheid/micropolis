package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Tunable;
import micropolisj.gameplay.setting.Tuning;
import org.junit.jupiter.api.Test;

/** The balancing values of a city, which the classic mode ignores. */
class CityTuningTest {
  private static final Tuning DEAR_ROADS = new Tuning(Map.of(Tunable.ROAD_COST, 15));

  private final City city = TownFixture.flatCity(1);
  private final CitySettings settings = city.getSettings();

  @Test
  void aNewCityPlaysWithTheDefaults() {
    settings.setMode(GameMode.MODERN);

    assertThat(settings.getTuning()).isEqualTo(Tuning.DEFAULT);
  }

  @Test
  void theModernModePlaysWithTheChangedValues() {
    settings.setMode(GameMode.MODERN);

    settings.setTuning(DEAR_ROADS);

    assertThat(settings.getTuning()).isEqualTo(DEAR_ROADS);
  }

  @Test
  void theClassicModePlaysWithTheDefaults() {
    settings.setMode(GameMode.CLASSIC);

    settings.setTuning(DEAR_ROADS);

    assertThat(settings.getTuning()).isEqualTo(Tuning.DEFAULT);
  }

  @Test
  void theChangedValuesReturnWithTheModernMode() {
    settings.setMode(GameMode.CLASSIC);
    settings.setTuning(DEAR_ROADS);

    settings.setMode(GameMode.MODERN);

    assertThat(settings.getTuning()).isEqualTo(DEAR_ROADS);
  }

  @Test
  void tellsTheListenersOfAChange() {
    CountingCityListener listener = new CountingCityListener();
    city.getCityEvents().subscribe(listener);

    settings.setTuning(DEAR_ROADS);

    assertThat(listener.getOptionsChanges()).hasValue(1);
  }
}
