package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.IZB;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/**
 * A factory in a low demand, in which only its neighbors make its place good enough to grow. Zones
 * that only grow or only shrink make the outcome independent of the dice.
 */
class IndustrialClusterGrowthTest {

  private static final int MANY_SCANS = 5_000;
  private static final int LOW_DEMAND = -100;

  private static CityParts town() {
    CityParts parts = ZoneTown.with(31, INDCLR);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.STEADY_ZONES, /* on= */ true);
    parts.getDemand().setIndValve(LOW_DEMAND);
    return parts;
  }

  private static int scanned(CityParts parts) {
    IndustrialZone zone = new IndustrialZone(parts);
    for (int i = 0;
        i < MANY_SCANS && parts.getMap().getTile(ZoneTown.X, ZoneTown.Y) == INDCLR;
        i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }
    return parts.getMap().getTile(ZoneTown.X, ZoneTown.Y);
  }

  @Test
  void factoryBesideThreeOthersGrows() {
    CityParts parts = town();
    ZoneTown.set(parts.getMap(), ZoneTown.X - 3, ZoneTown.Y, IZB);
    ZoneTown.set(parts.getMap(), ZoneTown.X + 3, ZoneTown.Y, IZB);
    ZoneTown.set(parts.getMap(), ZoneTown.X, ZoneTown.Y + 4, IZB);

    assertThat(scanned(parts)).isGreaterThan(INDCLR);
  }

  @Test
  void loneFactoryDoesNotGrow() {
    assertThat(scanned(town())).isEqualTo(INDCLR);
  }
}
