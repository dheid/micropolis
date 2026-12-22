package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** What counts as a decision that helped against taxes, unemployment, housing and pollution. */
class CityServicesTest {

  private static CityServices growth(int taxRate, int workplaces, int residentialZones) {
    return new CityServices(0, 0, 0, 0, 0, taxRate, workplaces, residentialZones);
  }

  @ParameterizedTest
  @CsvSource({"9, 7, true", "7, 7, false", "7, 9, false"})
  void creditsALowerTaxRate(int before, int now, boolean credited) {
    assertThat(growth(now, 0, 0).grewAgainst(CityProblem.TAXES, growth(before, 0, 0)))
        .isEqualTo(credited);
  }

  @ParameterizedTest
  @CsvSource({"10, 12, true", "10, 10, false"})
  void creditsMoreWorkplaces(int before, int now, boolean credited) {
    assertThat(growth(7, now, 0).grewAgainst(CityProblem.UNEMPLOYMENT, growth(7, before, 0)))
        .isEqualTo(credited);
  }

  @ParameterizedTest
  @CsvSource({"10, 12, true", "10, 10, false"})
  void creditsMoreResidentialZones(int before, int now, boolean credited) {
    assertThat(growth(7, 0, now).grewAgainst(CityProblem.HOUSING, growth(7, 0, before)))
        .isEqualTo(credited);
  }

  @Test
  void neverCreditsPollution() {
    assertThat(growth(7, 12, 12).grewAgainst(CityProblem.POLLUTION, growth(9, 10, 10))).isFalse();
  }
}
