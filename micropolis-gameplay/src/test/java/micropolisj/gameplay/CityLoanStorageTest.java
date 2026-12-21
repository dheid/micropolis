package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import micropolisj.gameplay.economy.LoanBalance;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** A city keeps its loan when it is saved and loaded, so that saving cannot cancel a debt. */
class CityLoanStorageTest {

  /** Long enough for weeks to pass, short enough not to settle the tax year. */
  private static final int TICKS = 200;

  private static final int DEBT = 3_000;

  private final City city = TownFixture.flatCity(1);

  private static LoanBalance balanceOf(City owner) {
    return owner.getStorage().capture().loan();
  }

  private static City borrowingCity(int seed) {
    City borrower = TownFixture.flatCity(seed);
    borrower.getSettings().setMode(GameMode.MODERN);
    borrower.getBudget().getLoan().borrow(DEBT);
    TownFixture.tick(borrower, TICKS);
    return borrower;
  }

  @Test
  void aSavedAndLoadedCityKeepsItsDebt() throws IOException {
    City borrower = borrowingCity(1);
    city.getStorage().open(new ByteArrayInputStream(borrower.getStorage().toBytes()));

    assertThat(balanceOf(city).debt()).isEqualTo(DEBT);
  }

  @Test
  void aSavedAndLoadedCityKeepsTheInterestOfTheRunningYear() throws IOException {
    City borrower = borrowingCity(1);
    city.getStorage().open(new ByteArrayInputStream(borrower.getStorage().toBytes()));

    assertThat(balanceOf(city).accruedInterest())
        .isEqualTo(balanceOf(borrower).accruedInterest())
        .isPositive();
  }

  @Test
  void aLoadedCityDropsTheLoanOfTheCityItReplaces() throws IOException {
    City borrower = borrowingCity(2);
    borrower.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));

    assertThat(balanceOf(borrower)).isEqualTo(LoanBalance.NONE);
  }
}
