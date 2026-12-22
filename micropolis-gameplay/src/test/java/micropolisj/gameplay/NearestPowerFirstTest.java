package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/**
 * A plant at 30,30 with a branch of three wires to the east and one of eight wires to the south,
 * where a shortage has to choose which end goes dark.
 */
class NearestPowerFirstTest {
  private static final int PLANT = 30;
  private static final int EAST_END = 33;
  private static final int SOUTH_END = 38;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final PowerGrid grid =
      new PowerGrid(parts.getMap(), parts.getCensus(), parts.getCityEvents(), parts.getSettings());

  NearestPowerFirstTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    // the tests give the capacity and list a plant that is not on the map
    parts.getSettings().switchRule(CityRule.SEPARATE_POWER_GRIDS, /* on= */ false);
    for (int x = PLANT + 1; x <= EAST_END; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, PLANT);
    }
    for (int y = PLANT + 1; y <= SOUTH_END; y++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, PLANT, y);
    }
    grid.addPlant(PLANT, PLANT);
  }

  private void rule(boolean on) {
    parts.getSettings().switchRule(CityRule.NEAREST_POWER_FIRST, on);
  }

  private List<Boolean> poweredWith(boolean on, int capacity) {
    rule(on);
    grid.addPlant(PLANT, PLANT);
    grid.distribute(capacity);
    List<Boolean> powered = new ArrayList<>();
    for (int x = PLANT; x <= EAST_END; x++) {
      powered.add(grid.isPowered(x, PLANT));
    }
    for (int y = PLANT + 1; y <= SOUTH_END; y++) {
      powered.add(grid.isPowered(PLANT, y));
    }
    return powered;
  }

  @Test
  void keepsTheEndOfTheShorterBranchLitWhenTheCapacityRunsShort() {
    rule(true);
    grid.distribute(7);

    assertThat(grid.isPowered(EAST_END, PLANT)).isTrue();
  }

  @Test
  void darkensTheFarEndOfTheLongerBranchWhenTheCapacityRunsShort() {
    rule(true);
    grid.distribute(7);

    assertThat(List.of(grid.isPowered(PLANT, PLANT + 3), grid.isPowered(PLANT, PLANT + 4)))
        .containsExactly(true, false);
  }

  @Test
  void reportsABrownoutWhenTheCapacityRunsShort() {
    rule(true);

    assertThat(grid.distribute(7)).isFalse();
  }

  @Test
  void reportsNoBrownoutWithEnoughCapacity() {
    rule(true);

    assertThat(grid.distribute(12)).isTrue();
  }

  @Test
  void powersTheSameTilesAsTheClassicWalkWithEnoughCapacity() {
    assertThat(poweredWith(/* on= */ true, 100)).isEqualTo(poweredWith(/* on= */ false, 100));
  }

  @Test
  void followsTheLastBranchFirstWithTheRuleOff() {
    rule(false);
    grid.distribute(7);

    assertThat(List.of(grid.isPowered(PLANT, PLANT + 6), grid.isPowered(EAST_END, PLANT)))
        .containsExactly(true, false);
  }

  @Test
  void spendsOneTileOfCapacityOnAnIsolatedPlant() {
    rule(true);
    grid.distribute(1);

    assertThat(List.of(grid.isPowered(PLANT, PLANT), grid.isPowered(PLANT + 1, PLANT)))
        .containsExactly(true, false);
  }
}
