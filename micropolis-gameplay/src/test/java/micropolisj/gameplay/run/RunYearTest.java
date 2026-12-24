package micropolisj.gameplay.run;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class RunYearTest {

  @Test
  void aYearKnowsItsPoints() {
    assertThat(new RunYear(50_000, 700).points()).isEqualTo(35_000);
  }

  @Test
  void refusesANegativePopulation() {
    assertThatIllegalArgumentException().isThrownBy(() -> new RunYear(-1, 700));
  }

  @Test
  void refusesANegativeRating() {
    assertThatIllegalArgumentException().isThrownBy(() -> new RunYear(1, -1));
  }

  @Test
  void refusesARatingAboveTheBest() {
    assertThatIllegalArgumentException().isThrownBy(() -> new RunYear(1, 1001));
  }
}
