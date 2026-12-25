package micropolisj.presentation.client.score.weekly;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WeekSeedsTest {

  private static final String WEEK = "2026-W52";

  @ParameterizedTest
  @CsvSource({
    "2026-12-27,2026-W52",
    "2026-12-28,2026-W53",
    "2027-01-03,2026-W53",
    "2027-01-04,2027-W01",
    "2027-01-18,2027-W03"
  })
  void namesTheIsoWeek(LocalDate day, String week) {
    assertThat(WeekSeeds.nameOf(day)).isEqualTo(week);
  }

  @ParameterizedTest
  @CsvSource({"2026-12-25,1", "2026-12-31,2", "2027-01-04,1", "2027-01-11,2", "2027-01-18,0"})
  void takesTheLevelFromTheWeekNumber(LocalDate day, int level) {
    assertThat(WeekSeeds.levelOf(day)).isEqualTo(level);
  }

  // the numbers come from Python: the first eight bytes of the digest, big-endian and signed
  @ParameterizedTest
  @CsvSource({"0,2647878541556834039", "19,77112304829780363"})
  void takesTheSeedFromTheDigestOfWeekAndTry(int attempt, long seed) {
    assertThat(WeekSeeds.seedOf(WEEK, attempt)).isEqualTo(seed);
  }

  @Test
  void takesTheFirstTryThatFits() {
    long third = WeekSeeds.seedOf(WEEK, 2);

    assertThat(WeekSeeds.choose(WEEK, seed -> seed == third)).isEqualTo(third);
  }

  @Test
  void takesTheLastTryWhenNoneFits() {
    assertThat(WeekSeeds.choose(WEEK, seed -> false)).isEqualTo(WeekSeeds.seedOf(WEEK, 19));
  }
}
