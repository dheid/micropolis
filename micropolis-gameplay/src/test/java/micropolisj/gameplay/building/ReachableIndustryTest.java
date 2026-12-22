package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.industrialZonePop;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

/** The industry of a city with {@link CityRule#REACHABLE_DESTINATIONS}. */
class ReachableIndustryTest {

  private static final int SCANS = 5_000;

  private final DeadEndTown town = new DeadEndTown(IZB);

  private int population() {
    return industrialZonePop(town.getParts().getMap().getTile(ZoneTown.X, ZoneTown.Y) & LOMASK);
  }

  private int mostWork() {
    IndustrialZone zone = new IndustrialZone(town.getParts());
    int most = 0;
    for (int i = 0; i < SCANS; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
      most = Math.max(most, population());
    }
    return most;
  }

  @Test
  void industryOnADeadEndDoesNotGrow() {
    assertThat(mostWork()).isEqualTo(1);
  }

  @Test
  void industryGrowsWhenTheRoadLeadsToHomes() {
    town.leadTo(HOUSE);

    assertThat(mostWork()).isGreaterThan(1);
  }
}
