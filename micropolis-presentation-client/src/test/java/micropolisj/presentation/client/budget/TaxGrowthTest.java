package micropolisj.presentation.client.budget;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TaxGrowthTest {
  @ParameterizedTest
  @CsvSource({
    "200, DRAWS_STRONGLY",
    "100, DRAWS_STRONGLY",
    "99, DRAWS",
    "1, DRAWS",
    "0, NEUTRAL",
    "-1, HOLDS_BACK",
    "-150, HOLDS_BACK",
    "-151, HOLDS_BACK_STRONGLY"
  })
  void putsTheBonusIntoOneOfFiveLevels(int bonus, TaxGrowth level) {
    assertThat(TaxGrowth.fromBonus(bonus)).isEqualTo(level);
  }
}
