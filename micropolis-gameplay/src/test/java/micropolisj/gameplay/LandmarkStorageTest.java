package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import micropolisj.foundation.map.LandmarkTiles;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.statistics.ChronicleEvent;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolResult;
import org.junit.jupiter.api.Test;

/** A landmark and the right to place one survive a city file and a checkpoint (#265). */
class LandmarkStorageTest {

  private static final int X = 10;
  private static final int Y = 10;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  LandmarkStorageTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getHistory().getChronicle().enter(ChronicleEvent.TOWN, 100);
  }

  private City loaded() throws IOException {
    City loaded = TownFixture.flatCity(2);
    loaded.getStorage().open(new ByteArrayInputStream(city.getStorage().toBytes()));
    return loaded;
  }

  @Test
  void keepsItsTileInACityFile() throws IOException {
    TownFixture.buildOk(city, MicropolisTool.LANDMARK, X, Y);

    assertThat(loaded().getCityMap().getTile(X, Y)).isEqualTo(LandmarkTiles.FOUNDERS_STATUE);
  }

  @Test
  void isStillEarnedInALoadedCity() throws IOException {
    assertThat(TownFixture.build(loaded(), MicropolisTool.LANDMARK, X, Y))
        .isEqualTo(ToolResult.SUCCESS);
  }

  @Test
  void isPlacedOnlyOnceInALoadedCity() throws IOException {
    TownFixture.buildOk(city, MicropolisTool.LANDMARK, X, Y);

    assertThat(TownFixture.build(loaded(), MicropolisTool.LANDMARK, X + 5, Y))
        .isEqualTo(ToolResult.UH_OH);
  }

  @Test
  void canBePlacedAgainAfterGoingBackToAnEarlierMoment() {
    CityCheckpoint before = city.getStorage().getCheckpoints().capture();
    TownFixture.buildOk(city, MicropolisTool.LANDMARK, X, Y);
    city.getStorage().getCheckpoints().restore(before);

    assertThat(TownFixture.build(city, MicropolisTool.LANDMARK, X + 5, Y))
        .isEqualTo(ToolResult.SUCCESS);
  }

  @Test
  void standsForAFountainInTheClassicLayout() {
    assertThat(TileConstants.standInOf(LandmarkTiles.FOUNDERS_STATUE))
        .isEqualTo(TileConstants.FOUNTAIN);
  }
}
