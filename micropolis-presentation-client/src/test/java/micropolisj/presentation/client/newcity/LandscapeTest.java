package micropolisj.presentation.client.newcity;

import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.WOODS_LOW;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.stream.IntStream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import org.junit.jupiter.api.Test;

class LandscapeTest {
  private final CityMap map = new City(new Random(1)).getCityMap();

  /** Fills {@code percent} of the map with {@code tile}, row by row from the top. */
  private void fill(int percent, char tile) {
    int count = map.getWidth() * map.getHeight() * percent / 100;
    IntStream.range(0, count)
        .forEach(i -> map.setTile(i % map.getWidth(), i / map.getWidth(), tile));
  }

  private void surroundWithWater() {
    IntStream.range(0, map.getWidth())
        .forEach(x -> {
          map.setTile(x, 0, RIVER);
          map.setTile(x, map.getHeight() - 1, RIVER);
        });
    IntStream.range(0, map.getHeight())
        .forEach(y -> {
          map.setTile(0, y, RIVER);
          map.setTile(map.getWidth() - 1, y, RIVER);
        });
  }

  @Test
  void waterOnEveryEdgeMakesAnIsland() {
    surroundWithWater();

    assertThat(Landscape.ofTiles(map)).isEqualTo(Landscape.ISLAND);
  }

  @Test
  void aBridgeOfLandToTheEdgeMakesNoIsland() {
    surroundWithWater();
    map.setTile(0, 50, WOODS_LOW);

    assertThat(Landscape.ofTiles(map)).isEqualTo(Landscape.PLAIN);
  }

  @Test
  void muchWoodMakesAForest() {
    fill(30, WOODS_LOW);

    assertThat(Landscape.ofTiles(map)).isEqualTo(Landscape.FOREST);
  }

  @Test
  void muchWaterMakesAWaterside() {
    fill(30, RIVER);

    assertThat(Landscape.ofTiles(map)).isEqualTo(Landscape.WATERSIDE);
  }

  @Test
  void openLandMakesAPlain() {
    fill(10, RIVER);

    assertThat(Landscape.ofTiles(map)).isEqualTo(Landscape.PLAIN);
  }
}
