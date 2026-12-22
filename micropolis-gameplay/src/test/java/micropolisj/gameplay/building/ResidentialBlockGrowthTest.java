package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The rule HOUSES_GROW_INTO_BLOCKS: eight houses become a block without a dense neighborhood. */
class ResidentialBlockGrowthTest {

  private static final int MANY_SCANS = 5_000;

  private static CityParts eightHousesInSparseTown(boolean rule) {
    CityParts parts = ZoneTown.with(41, RESCLR);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.STEADY_ZONES, /* on= */ true);
    parts.getSettings().switchRule(CityRule.HOUSES_GROW_INTO_BLOCKS, rule);
    // The road of the town leads nowhere, which would stop all growth with this rule.
    parts.getSettings().switchRule(CityRule.REACHABLE_DESTINATIONS, /* on= */ false);
    for (int dy = -1; dy <= 1; dy++) {
      for (int dx = -1; dx <= 1; dx++) {
        if (dx != 0 || dy != 0) {
          parts.getMap().setTile(ZoneTown.X + dx, ZoneTown.Y + dy, HOUSE);
        }
      }
    }
    return parts;
  }

  /** Zones beside the one under test; the scan then finds the given density at its center. */
  private static void zoneAt(CityParts parts, int dy, char tile) {
    parts.getMap().setTile(ZoneTown.X, ZoneTown.Y + dy, tile);
  }

  private static CityParts withDensity64() {
    CityParts parts = eightHousesInSparseTown(false);
    zoneAt(parts, 4, (char) (RZB + 2 * 9));
    zoneAt(parts, -4, RZB);
    zoneAt(parts, 6, RZB);
    parts.getScans().scanPopulationDensity();
    return parts;
  }

  private static CityParts withDensity66() {
    CityParts parts = eightHousesInSparseTown(false);
    zoneAt(parts, 4, (char) (RZB + 2 * 9));
    zoneAt(parts, -4, (char) (RZB + 9));
    parts.getScans().scanPopulationDensity();
    return parts;
  }

  private static boolean becomesBlock(CityParts parts) {
    ResidentialZone zone = new ResidentialZone(parts);
    for (int i = 0; i < MANY_SCANS; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
      if (parts.getMap().getTile(ZoneTown.X, ZoneTown.Y) != RESCLR) {
        return true;
      }
    }
    return false;
  }

  @Test
  void eightHousesBecomeABlockWithoutDensityWhenTheRuleIsOn() {
    assertThat(becomesBlock(eightHousesInSparseTown(true))).isTrue();
  }

  @Test
  void eightHousesStayWithoutDensityWhenTheRuleIsOff() {
    assertThat(becomesBlock(eightHousesInSparseTown(false))).isFalse();
  }

  @Test
  void eightHousesStayAtDensity64WhenTheRuleIsOff() {
    assertThat(becomesBlock(withDensity64())).isFalse();
  }

  @Test
  void eightHousesBecomeABlockAboveDensity64WhenTheRuleIsOff() {
    assertThat(becomesBlock(withDensity66())).isTrue();
  }
}
