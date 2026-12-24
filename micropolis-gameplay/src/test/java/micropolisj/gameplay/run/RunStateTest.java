package micropolisj.gameplay.run;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class RunStateTest {

  private static final RunYear YEAR = new RunYear(200, 600);

  private static RunState startedWith(int startWeek, int level) {
    return new RunState(
        1, RunStart.SCENARIO, 5, startWeek, level, GameMode.CLASSIC, Set.of(), List.of());
  }

  @Test
  void aYearIsAddedAfterTheEarlierOnes() {
    assertThat(RunStates.after(1).afterYear(YEAR).years())
        .containsExactly(new RunYear(100, 500), YEAR);
  }

  @Test
  void theHundredthYearIsAdded() {
    assertThat(RunStates.after(99).afterYear(YEAR).years()).hasSize(100).endsWith(YEAR);
  }

  @Test
  void theYearAfterTheHundredthAddsNothing() {
    RunState century = RunStates.after(100);

    assertThat(century.afterYear(YEAR)).isEqualTo(century);
  }

  @Test
  void refusesMoreThanAHundredYears() {
    assertThatIllegalArgumentException().isThrownBy(() -> RunStates.after(101));
  }

  @Test
  void refusesAnUnknownLevel() {
    assertThatIllegalArgumentException().isThrownBy(() -> startedWith(0, 3));
  }

  @Test
  void refusesANegativeStartWeek() {
    assertThatIllegalArgumentException().isThrownBy(() -> startedWith(-1, 0));
  }

  @Test
  void laterChangesOfTheRulesDoNotReachTheRun() {
    Set<CityRule> rules = EnumSet.of(CityRule.WIND_POWER);
    RunState run = new RunState(1, RunStart.NEW_MAP, 5, 0, 0, GameMode.MODERN, rules, List.of());

    rules.clear();

    assertThat(run.rules()).containsExactly(CityRule.WIND_POWER);
  }

  @Test
  void laterChangesOfTheYearsDoNotReachTheRun() {
    List<RunYear> years = new ArrayList<>(List.of(YEAR));
    RunState run = new RunState(1, RunStart.NEW_MAP, 5, 0, 0, GameMode.CLASSIC, Set.of(), years);

    years.clear();

    assertThat(run.years()).containsExactly(YEAR);
  }
}
