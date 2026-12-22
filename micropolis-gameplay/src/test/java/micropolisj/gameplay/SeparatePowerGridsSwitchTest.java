package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.power.PowerRefresh;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

/** When {@code SEPARATE_POWER_GRIDS} has an effect. */
class SeparatePowerGridsSwitchTest {
  private final TwoGrids town = new TwoGrids();

  private void switchOff(CityRule rule) {
    town.getParts().getSettings().switchRule(rule, /* on= */ false);
  }

  @Test
  void sharesThePoolBetweenTheGridsWithTheRuleOff() {
    switchOff(CityRule.SEPARATE_POWER_GRIDS);
    town.getGrid().distribute(TwoGrids.POOL);

    assertThat(town.powered()).containsExactly(800, 100);
  }

  @Test
  void sharesThePoolWithoutTheNearestFirstWalk() {
    switchOff(CityRule.NEAREST_POWER_FIRST);

    assertThat(town.getGrid().distribute(TwoGrids.POOL * 2)).isTrue();
  }

  @Test
  void powersTheSameTilesAtOnceAsTheWeeklyScan() {
    town.getGrid().restore();
    List<?> scanned = town.poweredPlaces();
    new PowerRefresh(town.getParts()).refresh();

    assertThat(town.poweredPlaces()).isEqualTo(scanned).hasSize(800);
  }
}
