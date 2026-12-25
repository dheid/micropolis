package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;
import micropolisj.gameplay.run.RunAid;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.run.RunStates;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Tunable;
import micropolisj.gameplay.setting.Tuning;
import org.junit.jupiter.api.Test;

/** The city tells its run about the aids that the player uses. */
class RunAidsTest {

  private final City city = TownFixture.flatCity(4);

  private Set<RunAid> aids() {
    return city.getRun().getState().map(RunState::aids).orElseThrow();
  }

  @Test
  void theKeyWordIsNoted() {
    city.getRun().begin(RunStates.fresh());

    city.getFundCheat().run();

    assertThat(aids()).containsExactly(RunAid.FUNDS_KEYWORD);
  }

  @Test
  void aSwitchedRuleIsNoted() {
    city.getRun().begin(RunStates.fresh());

    city.getSettings().switchRule(CityRule.WIND_POWER, /* on= */ true);

    assertThat(aids()).containsExactly(RunAid.CHANGED_RULES);
  }

  @Test
  void aChangedModeIsNoted() {
    city.getRun().begin(RunStates.fresh());

    city.getSettings().setMode(GameMode.MODERN);

    assertThat(aids()).containsExactly(RunAid.CHANGED_RULES);
  }

  @Test
  void aChangedTuningIsNoted() {
    city.getRun().begin(RunStates.fresh());
    Tunable tunable = Tunable.WIDE_ROAD_COST;

    city.getSettings().setTuning(new Tuning(Map.of(tunable, tunable.getDefaultValue() + 1)));

    assertThat(aids()).containsExactly(RunAid.CHANGED_RULES);
  }

  @Test
  void anEasierLevelIsNoted() {
    city.getSettings().setGameLevel(1);
    city.getRun().begin(RunStates.atLevel(1));

    city.getSettings().setGameLevel(0);

    assertThat(aids()).containsExactly(RunAid.EASIER_LEVEL);
  }

  @Test
  void theEverydayChoicesAreNoAid() {
    city.getRun().begin(RunStates.fresh());

    city.getSettings().toggleAutoBudget();
    city.getSettings().toggleAutoBulldoze();
    city.getSettings().toggleDisasters();

    assertThat(aids()).isEmpty();
  }
}
