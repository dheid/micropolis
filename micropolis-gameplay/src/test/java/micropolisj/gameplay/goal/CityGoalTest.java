package micropolisj.gameplay.goal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The condition of a year of each goal, at its limit and just beside it. */
class CityGoalTest {

  private static boolean isMet(CityGoal goal, CityYear year) {
    return goal.isMetBy(year, GoalProgress.begin(goal));
  }

  @ParameterizedTest
  @CsvSource({
    "95, 5, true",
    "949, 51, false",
    "30, 0, true",
    "29, 0, false",
    "29, 1, true",
    "28, 2, false"
  })
  void reliablePowerTakesPowerFor95PercentOfAtLeast30Zones(
      int powered, int unpowered, boolean met) {
    assertThat(isMet(CityGoal.RELIABLE_POWER, CityYears.zones(powered, unpowered))).isEqualTo(met);
  }

  @ParameterizedTest
  @CsvSource({"50000, true", "49999, false"})
  void aBigCityHas50000People(int population, boolean met) {
    assertThat(isMet(CityGoal.BIG_CITY, CityYears.people(population))).isEqualTo(met);
  }

  @ParameterizedTest
  @CsvSource({"2000, 0, true", "2000, -1, false", "1999, 0, false"})
  void aBalancedBudgetLosesNoMoneyInACityOf2000People(int population, int cashFlow, boolean met) {
    assertThat(isMet(CityGoal.BALANCED_BUDGET, CityYears.budget(population, cashFlow)))
        .isEqualTo(met);
  }

  @ParameterizedTest
  @CsvSource({"100000, 0, true", "99999, 0, false", "100000, 1, false"})
  void aFullTreasuryHolds100000AndOwesNothing(int funds, int debt, boolean met) {
    assertThat(isMet(CityGoal.FULL_TREASURY, CityYears.treasury(funds, debt))).isEqualTo(met);
  }

  @ParameterizedTest
  @CsvSource({"true, 10000, true", "true, 9999, false", "false, 10000, false"})
  void aRecoveredCityIsBackAtItsPeakAfterAFall(boolean fallen, int population, boolean met) {
    GoalProgress before =
        new GoalProgress(CityGoal.RECOVERY, 0, /* reached= */ false, 10_000, fallen);

    assertThat(CityGoal.RECOVERY.isMetBy(CityYears.people(population), before)).isEqualTo(met);
  }

  @Test
  void theNumbersThatFilesKeepStayAsTheyAre() {
    assertThat(Arrays.stream(CityGoal.values()).map(CityGoal::getNumber))
        .containsExactly(1, 2, 3, 4, 5);
  }
}
