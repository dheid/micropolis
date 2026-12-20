package micropolisj.gameplay.generation;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.WOODS;
import static micropolisj.foundation.map.TileConstants.WOODS_LOW;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import org.junit.jupiter.api.Test;

class TerrainSketchWritingTest {
  private final List<String> lines =
      new ArrayList<>(Collections.nCopies(CityMap.DEFAULT_HEIGHT, ".".repeat(120)));

  /** Fills a rectangle of the sketch with a character. */
  private void area(char kind, int left, int top, int width, int height) {
    IntStream.range(top, top + height)
        .forEach(y ->
            lines.set(
                y,
                new StringBuilder(lines.get(y))
                    .replace(left, left + width, String.valueOf(kind).repeat(width))
                    .toString()));
  }

  private CityMap draw() throws InvalidTerrainSketchException {
    City city = new City(new Random(1));
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents())
        .drawSketch(TerrainSketch.parse(lines));
    return city.getCityMap();
  }

  @Test
  void givesEveryTileTheKindOfTheSketch() throws InvalidTerrainSketchException {
    area('~', 10, 0, 4, 100); // river
    area('~', 40, 40, 8, 6); // lake
    area('T', 70, 20, 10, 8); // wood

    CityMap map = draw();

    assertThat(TerrainShares.ofTiles(map)).isEqualTo(new TerrainShares(4, 1, 95));
  }

  @Test
  void leavesOpenWaterInTheMiddleOfALake() throws InvalidTerrainSketchException {
    area('~', 40, 40, 8, 6);

    assertThat(draw().getTile(43, 43)).isEqualTo(RIVER);
  }

  @Test
  void givesWaterNextToLandAShore() throws InvalidTerrainSketchException {
    area('~', 40, 40, 8, 6);

    assertThat((int) draw().getTile(40, 43)).isBetween(RIVER + 1, WOODS_LOW - 1);
  }

  @Test
  void roundsTheEdgesOfWoods() throws InvalidTerrainSketchException {
    area('T', 70, 20, 10, 8);

    CityMap map = draw();

    assertThat(map.getTile(70, 20)).isNotIn(DIRT, WOODS);
  }

  @Test
  void keepsAWaterTileOnTheBorderWater() throws InvalidTerrainSketchException {
    area('~', 0, 50, 1, 1);

    assertThat((int) draw().getTile(0, 50)).isBetween(Integer.valueOf(RIVER), WOODS_LOW - 1);
  }

  @Test
  void fillsAMapOfWaterWithOpenWater() throws InvalidTerrainSketchException {
    area('~', 0, 0, 120, 100);

    assertThat(TerrainShares.ofTiles(draw())).isEqualTo(new TerrainShares(100, 0, 0));
  }

  @Test
  void replacesTheTerrainOfTheCity() throws InvalidTerrainSketchException {
    City city = new City(new Random(1));
    MapGenerator generator =
        new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents());
    generator.generateNewCity(3);

    generator.drawSketch(TerrainSketch.parse(lines));

    assertThat(TerrainShares.ofTiles(city.getCityMap())).isEqualTo(new TerrainShares(0, 0, 100));
  }

  @Test
  void drawsTheSameSketchTheSameWay() throws InvalidTerrainSketchException {
    area('~', 10, 0, 4, 100);

    assertThat(draw().getTiles()).isDeepEqualTo(draw().getTiles());
  }
}
