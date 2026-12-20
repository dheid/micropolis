package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The smallest population of each class. */
class SizeClassLimitTest {
  @ParameterizedTest
  @CsvSource({"0, 0", "1, 2001", "2, 10001", "3, 50001", "4, 100001", "5, 500001"})
  void namesTheSmallestPopulationOfAClass(int sizeClass, int population) {
    assertThat(SizeClass.smallestPopulationOf(sizeClass)).isEqualTo(population);
  }
}
