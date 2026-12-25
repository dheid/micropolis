package micropolisj.gameplay.run;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Tunable;
import micropolisj.gameplay.setting.Tuning;
import org.junit.jupiter.api.Test;

/** Which changes of the choices of the player are aids. */
class RunAidChoicesTest {

  private static final Set<CityRule> RULES = EnumSet.of(CityRule.WIND_POWER);

  private final CityRun run = new CityRun(new Random(1));

  private Set<RunAid> aidsAfter(int level, GameMode mode, Set<CityRule> rules, Tuning tuning) {
    run.begin(new RunState(1, RunStart.NEW_MAP, 5, 0, 1, GameMode.MODERN, RULES, List.of()));
    run.choicesChanged(level, mode, rules, tuning);
    return run.getState().orElseThrow().aids();
  }

  @Test
  void theChoicesOfTheStartAreNoAid() {
    assertThat(aidsAfter(1, GameMode.MODERN, RULES, Tuning.DEFAULT)).isEmpty();
  }

  @Test
  void anEasierLevelIsAnAid() {
    assertThat(aidsAfter(0, GameMode.MODERN, RULES, Tuning.DEFAULT))
        .containsExactly(RunAid.EASIER_LEVEL);
  }

  @Test
  void aHarderLevelIsNone() {
    assertThat(aidsAfter(2, GameMode.MODERN, RULES, Tuning.DEFAULT)).isEmpty();
  }

  @Test
  void anotherModeIsAnAid() {
    assertThat(aidsAfter(1, GameMode.CLASSIC, RULES, Tuning.DEFAULT))
        .containsExactly(RunAid.CHANGED_RULES);
  }

  @Test
  void aRuleSwitchedOffIsAnAid() {
    assertThat(aidsAfter(1, GameMode.MODERN, Set.of(), Tuning.DEFAULT))
        .containsExactly(RunAid.CHANGED_RULES);
  }

  @Test
  void aRuleThatOnlyChangesWhatIsShownIsNone() {
    Set<CityRule> rules = EnumSet.of(CityRule.WIND_POWER, CityRule.EARTHQUAKE_NOTICE);

    assertThat(aidsAfter(1, GameMode.MODERN, rules, Tuning.DEFAULT)).isEmpty();
  }

  @Test
  void aChangedBalancingValueIsAnAid() {
    Tunable tunable = Tunable.WIDE_ROAD_COST;
    Tuning tuning = new Tuning(Map.of(tunable, tunable.getDefaultValue() + 1));

    assertThat(aidsAfter(1, GameMode.MODERN, RULES, tuning)).containsExactly(RunAid.CHANGED_RULES);
  }

  @Test
  void anAidStaysWhenTheChangeIsTakenBack() {
    aidsAfter(0, GameMode.MODERN, RULES, Tuning.DEFAULT);

    run.choicesChanged(1, GameMode.MODERN, RULES, Tuning.DEFAULT);

    assertThat(run.getState().orElseThrow().aids()).containsExactly(RunAid.EASIER_LEVEL);
  }
}
