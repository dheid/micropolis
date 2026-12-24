package micropolisj.presentation.client.tool;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Tunable;
import micropolisj.gameplay.setting.Tuning;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The palette shows what the played city charges for a tool. */
class ToolPalettePriceTest {
  private final ToolPaletteModel model = new ToolPaletteModel(tool -> {});

  private static CityOptions optionsWithDearRoads(GameMode mode) {
    return new City(new Random(1))
        .getSettings()
        .getOptions()
        .withMode(mode)
        .withRules(mode.startingRules())
        .withTuning(new Tuning(Map.of(Tunable.ROAD_COST, 1500)));
  }

  @Test
  void showsTheChangedPriceOfTheCity() {
    model.offer(optionsWithDearRoads(GameMode.MODERN));

    model.select(MicropolisTool.ROADS);

    assertThat(model.cost()).isEqualTo("$1,500");
  }

  @Test
  void showsTheOriginalPriceInTheClassicMode() {
    model.offer(optionsWithDearRoads(GameMode.CLASSIC));

    model.select(MicropolisTool.ROADS);

    assertThat(model.cost()).isEqualTo("$10");
  }

  @Test
  void showsAnotherPriceOfTheChosenToolAtOnce() {
    model.select(MicropolisTool.ROADS);
    AtomicInteger changes = new AtomicInteger();
    model.subscribe(changes::incrementAndGet);

    model.offer(optionsWithDearRoads(GameMode.MODERN));

    assertThat(changes).hasValue(1);
  }

  @Test
  void takesTheRulesOfTheCityToo() {
    model.offer(optionsWithDearRoads(GameMode.MODERN).withRules(Set.of(CityRule.WIND_POWER)));

    assertThat(model.offers(MicropolisTool.WIND)).isTrue();
  }
}
