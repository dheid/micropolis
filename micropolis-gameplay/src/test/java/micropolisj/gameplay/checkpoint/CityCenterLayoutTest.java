package micropolisj.gameplay.checkpoint;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class CityCenterLayoutTest {

  private static final char COMMERCIAL_ZONE_CENTER = 436;

  private static CityParts parts() {
    CityParts parts = TownFixture.flatParts(1);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.SLOW_CITY_CENTER, /* on= */ true);
    return parts;
  }

  @Test
  void aCheckpointKeepsThatTheCenterIsKnown() {
    CityParts first = parts();
    City firstCity = new City(first);
    first.getMap().setTile(40, 40, COMMERCIAL_ZONE_CENTER);
    first.getScans().scanPopulationDensity();
    CityCheckpoint checkpoint = firstCity.getStorage().getCheckpoints().capture();
    CityParts second = parts();
    City secondCity = new City(second);
    secondCity.getStorage().getCheckpoints().restore(checkpoint);
    second.getMap().setTile(80, 40, COMMERCIAL_ZONE_CENTER);

    second.getScans().scanPopulationDensity();

    assertThat(second.getScans().getCenterX()).isEqualTo(41);
  }

  @Test
  void aCheckpointKeepsTheCenter() {
    CityParts first = parts();
    City firstCity = new City(first);
    first.getMap().setTile(40, 40, COMMERCIAL_ZONE_CENTER);
    first.getScans().scanPopulationDensity();
    CityCheckpoint checkpoint = firstCity.getStorage().getCheckpoints().capture();
    first.getScans().scanPopulationDensity();
    first.getMap().setTile(40, 40, (char) 0);
    first.getScans().scanPopulationDensity();

    firstCity.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(first.getScans().getCenterX()).isEqualTo(40);
  }
}
