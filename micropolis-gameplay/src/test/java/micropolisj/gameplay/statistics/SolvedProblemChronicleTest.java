package micropolisj.gameplay.statistics;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.event.MicropolisMessage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** A solved problem is a moment of the city, whatever the praise says about its cause. */
class SolvedProblemChronicleTest {

  @ParameterizedTest
  @CsvSource({
    "TAXES_SOLVED_BY_TAX_CUT, TAXES_SOLVED",
    "UNEMPLOYMENT_SOLVED_BY_JOBS, UNEMPLOYMENT_SOLVED",
    "HOUSING_SOLVED_BY_HOMES, HOUSING_SOLVED"
  })
  void recordsAPraisedCauseAsTheSolvedProblem(MicropolisMessage message, ChronicleEvent event) {
    assertThat(ChronicleEvent.ofMessage(message)).contains(event);
  }
}
