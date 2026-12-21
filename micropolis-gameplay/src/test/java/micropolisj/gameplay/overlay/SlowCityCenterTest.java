package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class SlowCityCenterTest {

  private static final char COMMERCIAL_ZONE_CENTER = 436;
  private static final char DIRT = 0;

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();
  private final PopulationDensityScan scan =
      new PopulationDensityScan(map, parts.getZones(), parts.getSettings());

  private void zoneAt(int x, int y) {
    map.setTile(x, y, COMMERCIAL_ZONE_CENTER);
  }

  private void ruleOn() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.SLOW_CITY_CENTER, /* on= */ true);
  }

  private int[] center() {
    return new int[] {scan.getCenterX(), scan.getCenterY()};
  }

  @Test
  void theFirstScanWithZonesTakesTheirMeanPosition() {
    ruleOn();
    zoneAt(40, 40);
    zoneAt(80, 40);

    scan.scan();

    assertThat(center()).containsExactly(60, 40);
  }

  @Test
  void aKnownCenterMovesOneTileTowardsTheMeanPosition() {
    ruleOn();
    zoneAt(40, 40);
    scan.scan();
    zoneAt(80, 40);

    scan.scan();

    assertThat(center()).containsExactly(41, 40);
  }

  @Test
  void aKnownCenterMovesOneTileInEachDirectionTowardsTheMeanPosition() {
    ruleOn();
    zoneAt(40, 40);
    scan.scan();
    zoneAt(20, 10);

    scan.scan();

    assertThat(center()).containsExactly(39, 39);
  }

  @Test
  void withoutTheRuleTheCenterJumpsToTheMeanPosition() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.SLOW_CITY_CENTER, /* on= */ false);
    zoneAt(40, 40);
    scan.scan();
    zoneAt(80, 40);

    scan.scan();

    assertThat(center()).containsExactly(60, 40);
  }

  @Test
  void aCityWithoutZonesForgetsItsCenter() {
    ruleOn();
    zoneAt(40, 40);
    scan.scan();
    map.setTile(40, 40, DIRT);
    scan.scan();
    zoneAt(80, 40);

    scan.scan();

    assertThat(center()).containsExactly(80, 40);
  }
}
