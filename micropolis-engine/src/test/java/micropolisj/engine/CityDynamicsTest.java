package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.engine.economy.BudgetNumbers;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

/** Longer-running behavior of a small powered city: growth and economy. */
class CityDynamicsTest {

  /** Enough steps for several census/budget cycles (one sim step per two animations). */
  private static final int LONG_RUN = 60_000;

  private static Micropolis grownTown(long seed) {
    Micropolis city = TestTown.town(seed);
    TestTown.tick(city, LONG_RUN);
    return city;
  }

  /** The notifications that a town sends while it grows. */
  private static List<String> notificationsOfAGrowingTown() {
    Micropolis city = TestTown.town(2);
    List<String> notifications = new ArrayList<>();
    city.getCityEvents()
        .addListener(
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
    TestTown.tick(city, LONG_RUN);
    return notifications;
  }

  @Test
  void cityGrowsOverTime() {
    assertThat(grownTown(2).getDemand().getTotalPopulation()).isPositive();
  }

  @Test
  void timeAdvancesWhileTheCityRuns() {
    assertThat(grownTown(2).getSimulation().time().getCityTime()).isGreaterThan(1000);
  }

  @Test
  void listenersHearAboutCensusAndFunds() {
    assertThat(notificationsOfAGrowingTown()).contains("census", "funds");
  }

  @Test
  void historyIsRecorded() {
    assertThat(grownTown(2).getHistory().getRes()).isNotEmpty();
  }

  @Test
  void budgetUsesTheTaxRateOfTheCity() {
    Micropolis city = grownTown(2);

    BudgetNumbers budget = city.generateBudget();

    assertThat(budget.getTaxRate()).isEqualTo(city.getBudget().getCityTax());
  }

  @Test
  void taxIncomeIsNeverNegative() {
    assertThat(grownTown(2).generateBudget().getTaxIncome()).isGreaterThanOrEqualTo(0);
  }

  @Test
  void higherTaxRateYieldsHigherIncome() {
    Micropolis low = grownTown(3);
    Micropolis high = grownTown(3);
    low.getBudget().setCityTax(3);
    high.getBudget().setCityTax(15);

    assertThat(high.generateBudget().getTaxIncome())
        .isGreaterThanOrEqualTo(low.generateBudget().getTaxIncome());
  }

  @Test
  void valvesStayWithinBounds() {
    Micropolis city = TestTown.town(5);
    List<Integer> valves = new ArrayList<>();
    for (int i = 0; i < 20; i++) {
      TestTown.tick(city, 3000);
      valves.add(city.getDemand().getResValve());
      valves.add(city.getDemand().getComValve());
      valves.add(city.getDemand().getIndValve());
    }

    assertThat(valves).allMatch(valve -> Math.abs(valve) <= 2000);
  }
}
