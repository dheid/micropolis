package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.RZB;
import static micropolisj.foundation.map.TileConstants.residentialZonePop;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.FlatParts;
import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** High-rises of a city with {@link CityRule#ZONES_NEED_ROADS} whose road is gone. */
class RoadlessHighRiseTest {

  private static final int SCANS = 5_000;

  /** The densest buildings, which send a trip in every step. */
  private static final char HOMES = (char) (RZB + 3 * GrowthZone.TILES_PER_ZONE);

  private static final char SHOPS = (char) (CZB + 4 * GrowthZone.TILES_PER_ZONE);
  private static final char FACTORIES = (char) (IZB + 3 * GrowthZone.TILES_PER_ZONE);

  /** A zone alone in a modern city whose draws never make an evaluation due. */
  private static CityParts alone(char center, boolean rule) {
    CityParts parts = FlatParts.drawing(new ScriptedDraws());
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, rule);
    ZoneTown.set(parts.getMap(), ZoneTown.X, ZoneTown.Y, center);
    return parts;
  }

  private static int center(CityParts parts) {
    return parts.getMap().getTile(ZoneTown.X, ZoneTown.Y) & LOMASK;
  }

  private static int afterOneStep(CityParts parts, TileBehavior zone) {
    zone.processTile(ZoneTown.X, ZoneTown.Y);
    return center(parts);
  }

  @Test
  void homesKeepTheirLevelWhileNoEvaluationIsDue() {
    CityParts parts = alone(HOMES, /* rule= */ true);

    assertThat(afterOneStep(parts, new ResidentialZone(parts))).isEqualTo(HOMES);
  }

  @Test
  void shopsKeepTheirLevelWhileNoEvaluationIsDue() {
    CityParts parts = alone(SHOPS, /* rule= */ true);

    assertThat(afterOneStep(parts, new CommercialZone(parts))).isEqualTo(SHOPS);
  }

  @Test
  void factoriesKeepTheirLevelWhileNoEvaluationIsDue() {
    CityParts parts = alone(FACTORIES, /* rule= */ true);

    assertThat(afterOneStep(parts, new IndustrialZone(parts))).isEqualTo(FACTORIES);
  }

  @Test
  void homesDeclineInTheLongRun() {
    CityParts parts = RoadlessTown.without(HOMES);
    ResidentialZone zone = new ResidentialZone(parts);
    for (int i = 0; i < SCANS; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
    }

    assertThat(residentialZonePop((char) center(parts))).isLessThan(residentialZonePop(HOMES));
  }

  @Test
  void homesLoseALevelAtTheirFirstTripWithoutTheRule() {
    CityParts parts = alone(HOMES, /* rule= */ false);

    assertThat(residentialZonePop((char) afterOneStep(parts, new ResidentialZone(parts))))
        .isLessThan(residentialZonePop(HOMES));
  }
}
