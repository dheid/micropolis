package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.function.Function;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/**
 * The rule BUILDINGS_FOLLOW_NEIGHBORHOOD: homes and shops take the look of their neighborhood, with
 * the same number of people in them.
 */
class BuildingRenovationTest {

  private static final int MANY_SCANS = 2_000;
  private static final int HIGH_DEMAND = 2_000;

  /** Home of the highest density and the lowest value class. */
  private static final char POOR_HOME = (char) (RZB + 3 * 9);

  /** Shop of the highest density and the lowest value class. */
  private static final char POOR_SHOP = (char) (CZB + 4 * 9);

  private static CityParts town(char center, boolean rule) {
    CityParts parts = ZoneTown.with(41, center);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.BUILDINGS_FOLLOW_NEIGHBORHOOD, rule);
    parts.getDemand().setResValve(HIGH_DEMAND);
    parts.getDemand().setComValve(HIGH_DEMAND);
    return parts;
  }

  private static void cutPower(CityParts parts) {
    int width = parts.getMap().getWidth();
    int height = parts.getMap().getHeight();
    parts.getPowerGrid().distribute(0, new boolean[height][width], new ArrayList<>());
  }

  private static char scanned(CityParts parts, Function<CityParts, BuildingBehavior> behavior) {
    BuildingBehavior zone = behavior.apply(parts);
    for (int i = 0; i < MANY_SCANS; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }
    return parts.getMap().getTile(ZoneTown.X, ZoneTown.Y);
  }

  @Test
  void homeOfTheHighestDensityReachesABetterClass() {
    assertThat((int) scanned(town(POOR_HOME, /* rule= */ true), ResidentialZone::new))
        .isGreaterThan(POOR_HOME)
        .matches(tile -> (tile - POOR_HOME) % (4 * 9) == 0, "has the same density");
  }

  @Test
  void shopOfTheHighestDensityReachesABetterClass() {
    assertThat((int) scanned(town(POOR_SHOP, /* rule= */ true), CommercialZone::new))
        .isGreaterThan(POOR_SHOP)
        .matches(tile -> (tile - POOR_SHOP) % (5 * 9) == 0, "has the same density");
  }

  @Test
  void homeKeepsItsPictureWhenTheRuleIsOff() {
    assertThat(scanned(town(POOR_HOME, /* rule= */ false), ResidentialZone::new))
        .isEqualTo(POOR_HOME);
  }

  @Test
  void shopKeepsItsPictureWhenTheRuleIsOff() {
    assertThat(scanned(town(POOR_SHOP, /* rule= */ false), CommercialZone::new))
        .isEqualTo(POOR_SHOP);
  }

  @Test
  void homeWithoutPowerKeepsItsClass() {
    CityParts parts = town(POOR_HOME, /* rule= */ true);
    cutPower(parts);

    assertThat((scanned(parts, ResidentialZone::new) - RZB) / (4 * 9)).isZero();
  }

  @Test
  void shopWithoutPowerKeepsItsClass() {
    CityParts parts = town(POOR_SHOP, /* rule= */ true);
    cutPower(parts);

    assertThat((scanned(parts, CommercialZone::new) - CZB) / (5 * 9)).isZero();
  }
}
