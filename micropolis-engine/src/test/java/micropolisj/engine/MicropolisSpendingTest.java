package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class MicropolisSpendingTest {

  private final Micropolis micropolis = new Micropolis(new Random(1));

  @ParameterizedTest(name = "spending {1} of {0} leaves {2}")
  @CsvSource({"1000, 300, 700", "500, 0, 500", "500, -200, 700", "100, 150, -50"})
  void spendingChangesTheFundsByTheAmount(int funds, int amount, int left) {
    micropolis.getBudget().setTotalFunds(funds);

    micropolis.getToolTarget().spend(amount);

    assertThat(micropolis.getBudget().getTotalFunds()).isEqualTo(left);
  }

  @Test
  void spendingSeveralTimesAccumulates() {
    micropolis.getBudget().setTotalFunds(1000);

    micropolis.getToolTarget().spend(100);
    micropolis.getToolTarget().spend(250);
    micropolis.getToolTarget().spend(50);

    assertThat(micropolis.getBudget().getTotalFunds()).isEqualTo(600);
  }

  @Test
  void spendingNotifiesListenersOfTheFunds() {
    CountingCityListener listener = new CountingCityListener();
    micropolis.getCityEvents().addListener(listener);

    micropolis.getToolTarget().spend(100);

    assertThat(listener.getFundsChanges()).hasValue(1);
  }
}
