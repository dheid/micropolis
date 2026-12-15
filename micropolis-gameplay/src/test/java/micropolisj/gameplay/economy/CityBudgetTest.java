package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CityBudgetTest {

  @Test
  void testTotalFunds() {
    CityBudget budget = new CityBudget();
    budget.setTotalFunds(1000);
    assertThat(budget.getTotalFunds()).isEqualTo(1000);
  }

  @Test
  void testTaxFund() {
    CityBudget budget = new CityBudget();
    budget.setTaxFund(500);
    assertThat(budget.getTaxFund()).isEqualTo(500);
  }

  @Test
  void replacesImpossibleValuesOfACityFile() {
    CityBudget budget = new CityBudget();
    budget.setCityTax(21);
    budget.setRoadPercent(2.0);
    budget.setFirePercent(-1.0);
    budget.setTotalFunds(-5);
    budget.sanitizeLoaded();
    assertThat(budget)
        .extracting(
            CityBudget::getCityTax,
            CityBudget::getTaxEffect,
            CityBudget::getRoadPercent,
            CityBudget::getFirePercent,
            CityBudget::getTotalFunds)
        .containsExactly(7, 7, 1.0, 0.0, 0);
  }

  @Test
  void keepsTheTaxYearItRestores() {
    CityBudget budget = new CityBudget();
    TaxYear year = new TaxYear(4800, -960, -480, -240, -150, 9, 20, 700, 600);

    budget.restore(year);

    assertThat(budget.getTaxYear()).isEqualTo(year);
  }

  @Test
  void replacesTooLowValuesOfALoadedTaxYear() {
    CityBudget budget = new CityBudget();
    budget.restore(
        new TaxYear(
            -1,
            Integer.MIN_VALUE,
            Integer.MIN_VALUE,
            Integer.MIN_VALUE,
            Integer.MIN_VALUE,
            -1,
            -1,
            -1,
            -1));

    budget.sanitizeLoaded();

    assertThat(budget.getTaxYear())
        .isEqualTo(
            new TaxYear(0, -333_333_333, -333_333_333, -333_333_333, -1_000_000_000, 7, 0, 0, 0));
  }

  @Test
  void replacesTooHighValuesOfALoadedTaxYear() {
    CityBudget budget = new CityBudget();
    budget.setCityTax(9);
    budget.restore(
        new TaxYear(
            Integer.MAX_VALUE,
            1,
            1,
            1,
            Integer.MAX_VALUE,
            21,
            Integer.MAX_VALUE,
            Integer.MAX_VALUE,
            Integer.MAX_VALUE));

    budget.sanitizeLoaded();

    assertThat(budget.getTaxYear())
        .isEqualTo(new TaxYear(1_000_000_000, 0, 0, 0, 1_000_000_000, 9, 32, 1000, 1000));
  }
}
