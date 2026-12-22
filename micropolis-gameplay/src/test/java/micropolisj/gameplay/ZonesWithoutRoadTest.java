package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The zones without road as the city tells them, which {@link CityRule#ZONES_NEED_ROADS} shows. */
class ZonesWithoutRoadTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  ZonesWithoutRoadTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);
    parts.getMap().setTilePower(X, Y, /* power= */ true);
  }

  @Test
  void tellsTheZoneWithoutRoad() {
    assertThat(city.getZoneQuery().zonesWithoutRoad()).containsExactly(new CityLocation(X, Y));
  }

  @Test
  void tellsNoneWithTheRuleOff() {
    parts.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ false);

    assertThat(city.getZoneQuery().zonesWithoutRoad()).isEmpty();
  }

  @Test
  void tellsNoneInTheClassicMode() {
    parts.getSettings().setMode(GameMode.CLASSIC);

    assertThat(city.getZoneQuery().zonesWithoutRoad()).isEmpty();
  }

  @Test
  void leavesTheMapAsItWasByAsking() {
    city.getZoneQuery().zonesWithoutRoad();

    assertThat(parts.getMap().isTilePowered(X, Y)).isTrue();
  }
}
