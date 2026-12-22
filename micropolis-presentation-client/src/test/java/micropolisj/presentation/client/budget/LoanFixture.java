package micropolisj.presentation.client.budget;

import java.util.Random;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;

/** A city and the loan model of its budget form, for the tests of the loan section. */
final class LoanFixture {
  @Getter(AccessLevel.PACKAGE)
  private final City city = new City(new Random(5));

  LoanModel model() {
    return BudgetForm.from(city.getBudget(), city.getBudgetNumbers(), city.getSettings()).loan();
  }

  /** Puts the city in the modern mode with the rule of the loan on or off. */
  void modern(boolean ruleOn) {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.MUNICIPAL_LOAN, ruleOn);
  }
}
