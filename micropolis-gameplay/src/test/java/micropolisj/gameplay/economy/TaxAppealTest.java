package micropolisj.gameplay.economy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TaxAppealTest {
  @ParameterizedTest
  @CsvSource({
    "0, 0, 200",
    "7, 0, 0",
    "6, 1, 0",
    "5, 2, 0",
    "9, 0, -40",
    "20, 0, -600",
    "20, 2, -600"
  })
  void addsABonusBelowTheNeutralRateAndAPenaltyAboveIt(int taxEffect, int gameLevel, int bonus) {
    assertThat(TaxAppeal.bonus(taxEffect, gameLevel)).isEqualTo(bonus);
  }
}
