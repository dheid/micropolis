package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/**
 * The yearly settlement of taxes and department costs must never leave the funds negative (#321).
 */
class TaxYearSettlementTest {

  @Test
  void spendingDuringTheYearDoesNotLeaveTheFundsNegativeAtItsSettlement() {
    City city = TownFixture.town(1);
    // A long road network makes the yearly road costs larger than the money left after spending.
    for (int y = 30; y <= 40; y += 2) {
      for (int x = 20; x < 90; x++) {
        TownFixture.build(city, MicropolisTool.ROADS, x, y);
      }
    }

    // Weeks of the year pass with the roads funded in full; their costs are booked as escrow.
    TownFixture.tick(city, 400);
    // The player spends nearly all the money in the middle of the year.
    city.getBudget().setTotalFunds(45);

    // Run on through the settlement of the year and record the lowest funds on the way.
    int lowest = Integer.MAX_VALUE;
    for (int i = 0; i < 2000; i++) {
      city.getSimulation().step().animate();
      lowest = Math.min(lowest, city.getBudget().getTotalFunds());
    }

    assertThat(lowest).isGreaterThanOrEqualTo(0);
  }
}
