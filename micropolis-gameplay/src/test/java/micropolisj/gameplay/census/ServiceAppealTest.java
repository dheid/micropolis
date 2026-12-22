package micropolisj.gameplay.census;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.economy.CityBudget;
import micropolisj.gameplay.economy.TaxYear;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

/** The tax effect the demand feels with and without well run police and fire departments. */
class ServiceAppealTest {

  private final CityBudget budget = new CityBudget();
  private final Census census = new Census();

  private int felt(boolean rule) {
    return ServiceAppeal.feltTaxEffect(
        budget, census, asked -> rule && asked == CityRule.SERVICES_ATTRACT);
  }

  private void buildStations() {
    census.count(CensusCounter.POLICE_STATION);
    census.count(CensusCounter.FIRE_STATION);
  }

  private void departments(int taxEffect, int policeEffect, int fireEffect) {
    budget.restore(new TaxYear(0, 0, 0, 0, 0, taxEffect, 32, policeEffect, fireEffect));
  }

  @Test
  void fullDepartmentsLowerTheTaxTheDemandFeelsByOne() {
    buildStations();

    assertThat(felt(true)).isEqualTo(6);
  }

  @Test
  void anUnderfundedPoliceGivesNoRelief() {
    buildStations();
    departments(7, 999, 1000);

    assertThat(felt(true)).isEqualTo(7);
  }

  @Test
  void anUnderfundedFireDepartmentGivesNoRelief() {
    buildStations();
    departments(7, 1000, 999);

    assertThat(felt(true)).isEqualTo(7);
  }

  @Test
  void aCityWithoutFireStationGetsNoRelief() {
    census.count(CensusCounter.POLICE_STATION);

    assertThat(felt(true)).isEqualTo(7);
  }

  @Test
  void aCityWithoutPoliceStationGetsNoRelief() {
    census.count(CensusCounter.FIRE_STATION);

    assertThat(felt(true)).isEqualTo(7);
  }

  @Test
  void theFeltTaxNeverFallsBelowZero() {
    buildStations();
    departments(0, 1000, 1000);

    assertThat(felt(true)).isZero();
  }

  @Test
  void withoutTheRuleTheTaxStays() {
    buildStations();

    assertThat(felt(false)).isEqualTo(7);
  }
}
