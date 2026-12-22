package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CensusCounter;
import micropolisj.gameplay.census.Census;
import org.junit.jupiter.api.Test;

class CultureBuildingValueAssessedTest {

  private static int assessed(CensusCounter counter) {
    Census census = new Census();
    census.add(counter, 2);
    return AssessedValue.assess(census);
  }

  @Test
  void valuesAStageAtItsPrice() {
    assertThat(assessed(CensusCounter.OPEN_AIR_STAGE)).isEqualTo(3_000_000);
  }

  @Test
  void valuesALargeParkAtItsPrice() {
    assertThat(assessed(CensusCounter.LARGE_PARK)).isEqualTo(1_600_000);
  }
}
