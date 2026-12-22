package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** A wind plant burns, floods and is kept like any building of one tile (#398). */
class WindPlantDestructionTest {

  private static final int PLANT = 10;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  WindPlantDestructionTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.WIND, PLANT, PLANT);
  }

  private void spread(int hazard) {
    city.getCityMap().setTile(PLANT - 1, PLANT, (char) hazard);
    city.getCityMap().setTile(PLANT + 1, PLANT, (char) hazard);
    city.getCityMap().setTile(PLANT, PLANT - 1, (char) hazard);
    city.getCityMap().setTile(PLANT, PLANT + 1, (char) hazard);
    TownFixture.tick(city, 400);
  }

  private boolean stands() {
    return city.getCityMap().getTile(PLANT, PLANT) == TileConstants.WIND_PLANT;
  }

  @Test
  void isBurnedByAFireBesideIt() {
    spread(TileConstants.FIRE);

    assertThat(stands()).isFalse();
  }

  @Test
  void isWashedAwayByAFloodBesideIt() {
    parts.getDisasters().setFloodCnt(30);
    spread(TileConstants.FLOOD);

    assertThat(stands()).isFalse();
  }
}
