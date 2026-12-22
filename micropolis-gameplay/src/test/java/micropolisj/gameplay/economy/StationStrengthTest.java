package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StationStrengthTest {

  private final CityBudget budget = new CityBudget();

  private boolean fullWith(int policeEffect, int fireEffect) {
    budget.restore(new TaxYear(0, 0, 0, 0, 0, 7, 32, policeEffect, fireEffect));
    return budget.hasFullStationStrength();
  }

  @Test
  void bothDepartmentsAtFullStrength() {
    assertThat(fullWith(1000, 1000)).isTrue();
  }

  @Test
  void aWeakPoliceIsNotFullStrength() {
    assertThat(fullWith(999, 1000)).isFalse();
  }

  @Test
  void aWeakFireDepartmentIsNotFullStrength() {
    assertThat(fullWith(1000, 999)).isFalse();
  }
}
