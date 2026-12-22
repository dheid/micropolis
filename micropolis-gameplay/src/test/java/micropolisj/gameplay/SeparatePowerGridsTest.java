package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Each grid lives on its own plants (rule {@code SEPARATE_POWER_GRIDS}). */
class SeparatePowerGridsTest {
  private final TwoGrids town = new TwoGrids();

  @Test
  void feedsTheLargeGridWithItsPlantAloneAndTheSmallOneCompletely() {
    town.getGrid().distribute(TwoGrids.POOL);

    assertThat(town.powered()).containsExactly(700, 100);
  }

  @Test
  void reportsABrownoutWhenOneGridRunsShort() {
    assertThat(town.getGrid().distribute(TwoGrids.POOL)).isFalse();
  }

  @Test
  void powersTheWholeLargeGridWithASecondPlantConnectedToIt() {
    town.plant(TwoGrids.LARGE_X + 20, TwoGrids.Y);
    town.getGrid().distribute(TwoGrids.POOL);

    assertThat(town.powered()).containsExactly(800, 100);
  }

  @Test
  void getsNoHelpFromAPlantConnectedToNothing() {
    town.plant(100, 80);
    town.getGrid().distribute(TwoGrids.POOL);

    assertThat(town.powered()).containsExactly(700, 100);
  }

  @Test
  void reportsNoBrownoutWithEnoughPowerInEachGrid() {
    town.plant(TwoGrids.LARGE_X + 20, TwoGrids.Y);

    assertThat(town.getGrid().distribute(TwoGrids.POOL)).isTrue();
  }

  @Test
  void leavesNoPlantListedAfterTheWalk() {
    town.getGrid().distribute(TwoGrids.POOL);

    assertThat(town.getGrid().getPlants()).isEmpty();
  }

  @Test
  void powersTheSameGridsAgainAfterAWalk() {
    town.getGrid().distribute(TwoGrids.POOL);
    town.getGrid().addPlant(TwoGrids.SMALL_X, TwoGrids.Y);
    town.getGrid().distribute(TwoGrids.POOL);

    assertThat(town.powered()).containsExactly(0, 100);
  }
}
