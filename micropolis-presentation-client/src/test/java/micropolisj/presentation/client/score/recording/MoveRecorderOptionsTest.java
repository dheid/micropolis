package micropolisj.presentation.client.score.recording;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import java.util.Set;
import micropolisj.gameplay.move.CloseReason;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.setting.Tunable;
import micropolisj.gameplay.setting.Tuning;
import org.junit.jupiter.api.Test;

class MoveRecorderOptionsTest {

  private final RecordedTown town = new RecordedTown();

  @Test
  void choicesThatDifferFromTheFoundingAreNotedAtOnce() {
    town.getCity().getSettings().toggleAutoBulldoze();

    town.followed();

    assertThat(town.logged())
        .containsExactly(
            new LoggedMove(
                0,
                new OptionsMove(
                    /* autoBulldoze= */ false,
                    /* autoBudget= */ false,
                    /* autoGo= */ false,
                    Speed.NORMAL,
                    /* noDisasters= */ true,
                    0,
                    GameMode.MODERN,
                    GameMode.MODERN.startingRules())));
  }

  @Test
  void aChangedRuleIsNotedWithAllOptions() {
    town.followed().getCity().getSettings().switchRule(CityRule.MUNICIPAL_LOAN, /* on= */ false);

    assertThat(town.moves())
        .singleElement()
        .extracting(move -> ((OptionsMove) move).rules())
        .isEqualTo(town.getCity().getSettings().getOptions().rules());
  }

  @Test
  void anOptionSetToWhatItIsGivesNoMove() {
    town.followed().getActions().setSpeed(Speed.NORMAL);

    assertThat(town.logged()).isEmpty();
  }

  @Test
  void aChangedBalancingValueClosesTheLog() {
    Tuning changed = new Tuning(Map.of(Tunable.ROAD_COST, 11));

    town.followed().getCity().getSettings().setTuning(changed);

    assertThat(town.getRecorder().getLog().orElseThrow().getCloseReason())
        .contains(CloseReason.UNKNOWN_CHANGE);
  }

  @Test
  void theRulesOfTheFoundingAreNoChange() {
    Set<CityRule> founded = town.getCity().getSettings().getOptions().rules();

    town.followed().getCity().getSettings().switchRule(founded.iterator().next(), /* on= */ true);

    assertThat(town.logged()).isEmpty();
  }
}
