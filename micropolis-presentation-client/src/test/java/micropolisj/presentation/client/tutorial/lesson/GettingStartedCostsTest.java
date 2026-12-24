package micropolisj.presentation.client.tutorial.lesson;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.Tunable;
import micropolisj.gameplay.setting.Tuning;
import org.junit.jupiter.api.Test;

/** The first lesson notices missing money by what the city charges, not by the original costs. */
class GettingStartedCostsTest {
  private static final String NO_MONEY = "tutorial.getting_started.recovery.no_money";

  private final LessonPlayer player = new LessonPlayer();

  private String shownTextWith(int funds, Map<Tunable, Integer> costs) {
    City city = player.getTown().getCity();
    city.getSettings().setTuning(new Tuning(costs));
    city.getBudget().setTotalFunds(funds);
    player.getTown().getTutorial().cityChanged();
    return player.getTown().shown().textKey();
  }

  @Test
  void saysWhatToDoWithoutTheMoneyForADearerTool() {
    player.playUpTo("power");

    assertThat(shownTextWith(400, Map.of(Tunable.WIRE_COST, 500))).isEqualTo(NO_MONEY);
  }

  @Test
  void goesOnWithTheMoneyForACheaperTool() {
    player.playUpTo("homes");

    assertThat(shownTextWith(50, Map.of(Tunable.RESIDENTIAL_COST, 40))).isNotEqualTo(NO_MONEY);
  }

  @Test
  void anyPowerPlantTheCityCanPayWillDo() {
    player.playUpTo("plant");

    assertThat(
            shownTextWith(
                2000, Map.of(Tunable.WIND_POWER_COST, 4000, Tunable.COAL_POWER_COST, 1000)))
        .isNotEqualTo(NO_MONEY);
  }
}
