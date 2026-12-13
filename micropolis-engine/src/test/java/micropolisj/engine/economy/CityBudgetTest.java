package micropolisj.engine.economy;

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
}
