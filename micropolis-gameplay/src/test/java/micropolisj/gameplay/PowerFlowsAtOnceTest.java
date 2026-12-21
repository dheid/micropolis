package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/**
 * The rule POWER_FLOWS_AT_ONCE: a zone that an action of the player connects to a plant or cuts off
 * changes its power bit with the action and not with the scans of the weeks after it.
 */
class PowerFlowsAtOnceTest {
  private static final int PLANT_X = 20;
  private static final int PLANT_Y = 24;
  private static final int ZONE_X = 25;
  private static final int ZONE_Y = 23;
  private static final int WIRE_Y = 25;
  private static final int LAST_WIRE_X = 24;
  private static final int TWO_WEEKS = 80;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  /** The plant and the zone, with a wire from the plant that stops one tile short of the zone. */
  private void layOutTownWithAGap(GameMode mode, boolean rule) {
    parts.getSettings().setMode(mode);
    parts.getSettings().switchRule(CityRule.POWER_FLOWS_AT_ONCE, rule);
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, PLANT_X, PLANT_Y);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, ZONE_X, ZONE_Y);
    for (int x = PLANT_X + 3; x < LAST_WIRE_X; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, WIRE_Y);
    }
  }

  private void closeTheGap() {
    TownFixture.buildOk(city, MicropolisTool.WIRE, LAST_WIRE_X, WIRE_Y);
  }

  private boolean isZonePowered() {
    return city.getCityMap().isTilePowered(ZONE_X, ZONE_Y);
  }

  @Test
  void aZoneConnectedByAWireIsPoweredWithTheAction() {
    layOutTownWithAGap(GameMode.MODERN, /* rule= */ true);

    closeTheGap();

    assertThat(isZonePowered()).isTrue();
  }

  @Test
  void aZoneConnectedByAWireWaitsForTheScansWithTheRuleOff() {
    layOutTownWithAGap(GameMode.MODERN, /* rule= */ false);

    closeTheGap();

    assertThat(isZonePowered()).isFalse();
  }

  @Test
  void aZoneConnectedByAWireWaitsForTheScansInTheClassicMode() {
    layOutTownWithAGap(GameMode.CLASSIC, /* rule= */ true);

    closeTheGap();

    assertThat(isZonePowered()).isFalse();
  }

  @Test
  void aZoneBuiltBesideAPoweredWireIsPoweredWithTheAction() {
    layOutTownWithAGap(GameMode.MODERN, /* rule= */ true);
    closeTheGap();

    TownFixture.buildOk(city, MicropolisTool.COMMERCIAL, LAST_WIRE_X, WIRE_Y + 2);

    assertThat(city.getCityMap().isTilePowered(LAST_WIRE_X, WIRE_Y + 2)).isTrue();
  }

  @Test
  void aZoneCutOffByTheBulldozerLosesItsPowerWithTheAction() {
    layOutTownWithAGap(GameMode.MODERN, /* rule= */ true);
    closeTheGap();
    TownFixture.tick(city, TWO_WEEKS);

    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, LAST_WIRE_X, WIRE_Y);

    assertThat(isZonePowered()).isFalse();
  }

  @Test
  void aZoneCutOffByTheBulldozerKeepsItsPowerUntilTheScansWithTheRuleOff() {
    layOutTownWithAGap(GameMode.MODERN, /* rule= */ false);
    closeTheGap();
    TownFixture.tick(city, TWO_WEEKS);

    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, LAST_WIRE_X, WIRE_Y);

    assertThat(isZonePowered()).isTrue();
  }
}
