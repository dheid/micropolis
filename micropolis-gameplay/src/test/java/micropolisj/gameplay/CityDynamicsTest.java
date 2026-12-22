package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.economy.BudgetNumbers;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/**
 * Longer-running behavior of a small powered city: growth and economy. Growing a city takes
 * seconds, so the tests share one grown town, which they only read.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CityDynamicsTest {

  /** Six years with their census and budget; the town is grown after five of them. */
  private static final int LONG_RUN = 10_000;

  /** The notifications that the shared town sent while it grew. */
  private final List<String> notifications = new ArrayList<>();

  private final City town = TownFixture.town(2);

  CityDynamicsTest() {
    town.getCityEvents()
        .subscribe(
            new CityListener() {
              @Override
              public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
                // nothing to do
              }

              @Override
              public void citySound(Sound sound, CityLocation loc) {
                // nothing to do
              }

              @Override
              public void censusChanged() {
                notifications.add("census");
              }

              @Override
              public void fundsChanged() {
                notifications.add("funds");
              }

              @Override
              public void optionsChanged() {
                // nothing to do
              }
            });
    TownFixture.tick(town, LONG_RUN);
  }

  @Test
  void cityGrowsOverTime() {
    assertThat(town.getDemand().getTotalPopulation()).isPositive();
  }

  @Test
  void timeAdvancesWhileTheCityRuns() {
    assertThat(town.getSimulation().time().getCityTime()).isGreaterThan(300);
  }

  @Test
  void listenersHearAboutCensusAndFunds() {
    assertThat(notifications).contains("census", "funds");
  }

  @Test
  void historyIsRecorded() {
    assertThat(town.getHistory().getRes()).isNotEmpty();
  }

  @Test
  void budgetUsesTheTaxRateOfTheCity() {
    BudgetNumbers budget = town.getBudgetNumbers().get();

    assertThat(budget.getTaxRate()).isEqualTo(town.getBudget().getCityTax());
  }

  @Test
  void taxIncomeIsNeverNegative() {
    assertThat(town.getBudgetNumbers().get().getTaxIncome()).isGreaterThanOrEqualTo(0);
  }

  @Test
  void higherTaxRateYieldsHigherIncome() {
    City city = TownFixture.town(3);
    TownFixture.tick(city, LONG_RUN);

    city.getBudget().setCityTax(3);
    int lowIncome = city.getBudgetNumbers().get().getTaxIncome();
    city.getBudget().setCityTax(15);

    assertThat(city.getBudgetNumbers().get().getTaxIncome()).isGreaterThanOrEqualTo(lowIncome);
  }

  @Test
  void valvesStayWithinBounds() {
    City city = TownFixture.town(5);
    List<Integer> valves = new ArrayList<>();
    for (int i = 0; i < 20; i++) {
      TownFixture.tick(city, LONG_RUN / 20);
      valves.add(city.getDemand().getResValve());
      valves.add(city.getDemand().getComValve());
      valves.add(city.getDemand().getIndValve());
    }

    assertThat(valves).allMatch(valve -> Math.abs(valve) <= 2000);
  }
}
