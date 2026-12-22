package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.HRAIL;
import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.ZoneTown;
import micropolisj.gameplay.setting.CityRule;
import org.junit.jupiter.api.Test;

/** Empty zones of a city with {@link CityRule#ZONES_NEED_ROADS}. */
class RoadlessZoneTest {

  private static final int SCANS = 5_000;

  /** Whether anything is ever built on the zone: a house beside its center, or a new picture. */
  private static boolean getsBuiltOn(CityParts parts, TileBehavior zone) {
    String empty = picture(parts);
    for (int i = 0; i < SCANS; i++) {
      zone.processTile(ZoneTown.X, ZoneTown.Y);
      if (!picture(parts).equals(empty)) {
        return true;
      }
    }
    return false;
  }

  private static String picture(CityParts parts) {
    StringBuilder tiles = new StringBuilder();
    for (int y = ZoneTown.Y - 1; y <= ZoneTown.Y + 1; y++) {
      for (int x = ZoneTown.X - 1; x <= ZoneTown.X + 1; x++) {
        tiles.append(parts.getMap().getTile(x, y) & LOMASK).append(' ');
      }
    }
    return tiles.toString();
  }

  @Test
  void noHomeIsBuiltWithoutARoad() {
    CityParts parts = RoadlessTown.without(RESCLR);

    assertThat(getsBuiltOn(parts, new ResidentialZone(parts))).isFalse();
  }

  @Test
  void noShopIsBuiltWithoutARoad() {
    CityParts parts = RoadlessTown.without(COMCLR);

    assertThat(getsBuiltOn(parts, new CommercialZone(parts))).isFalse();
  }

  @Test
  void noFactoryIsBuiltWithoutARoad() {
    CityParts parts = RoadlessTown.without(INDCLR);

    assertThat(getsBuiltOn(parts, new IndustrialZone(parts))).isFalse();
  }

  @Test
  void homesAreBuiltBesideARoad() {
    CityParts parts = RoadlessTown.with(RESCLR, ROADS);

    assertThat(getsBuiltOn(parts, new ResidentialZone(parts))).isTrue();
  }

  @Test
  void shopsAreBuiltBesideARoad() {
    CityParts parts = RoadlessTown.with(COMCLR, ROADS);

    assertThat(getsBuiltOn(parts, new CommercialZone(parts))).isTrue();
  }

  @Test
  void factoriesAreBuiltBesideARoad() {
    CityParts parts = RoadlessTown.with(INDCLR, ROADS);

    assertThat(getsBuiltOn(parts, new IndustrialZone(parts))).isTrue();
  }

  @Test
  void aRailIsNoRoadWithTheStationRule() {
    CityParts parts = RoadlessTown.with(RESCLR, HRAIL);

    assertThat(getsBuiltOn(parts, new ResidentialZone(parts))).isFalse();
  }

  @Test
  void aRailCountsAsARoadWithoutTheStationRule() {
    CityParts parts = RoadlessTown.with(RESCLR, HRAIL);
    parts.getSettings().switchRule(CityRule.TRAIN_STATIONS, /* on= */ false);

    assertThat(getsBuiltOn(parts, new ResidentialZone(parts))).isTrue();
  }
}
