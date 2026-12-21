package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The division of a money shortage follows the rule {@link CityRule#SHARED_SHORTAGE}. */
class SharedShortageRuleTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  private BudgetNumbers budgetWithShortage(boolean ruleOn) {
    TownFixture.buildTown(city);
    TownFixture.buildOk(city, MicropolisTool.FIRE, 30, 30);
    TownFixture.buildOk(city, MicropolisTool.POLICE, 40, 30);
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.SHARED_SHORTAGE, ruleOn);
    TownFixture.tick(city, 200);
    parts.getFinances().getBudget().setTotalFunds(150);
    return parts.getFinances().generateBudget();
  }

  @Test
  void theRuleGivesRoadsAndPoliceTheSameShareOfTheirRequests() {
    BudgetNumbers b = budgetWithShortage(true);
    assertThat(b.getPolicePercent()).isCloseTo(b.getRoadPercent(), within(0.02));
  }

  @Test
  void withTheRuleOffThePoliceGetsLessThanTheRoads() {
    BudgetNumbers b = budgetWithShortage(false);
    assertThat(b.getPolicePercent()).isLessThan(b.getRoadPercent());
  }
}
