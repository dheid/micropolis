package micropolisj.gameplay.generation;

import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.WOODS_HIGH;
import static micropolisj.foundation.map.TileConstants.WOODS_LOW;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.stream.IntStream;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityMap;
import org.junit.jupiter.api.Test;

class TerrainSharesTest {
  private final City city = new City(new Random(1));
  private final CityMap map = city.getCityMap();

  /** Sets the next {@code count} tiles from the index {@code from}, row by row. */
  private void fill(int from, int count, int tile) {
    IntStream.range(from, from + count)
        .forEach(i -> map.setTile(i % map.getWidth(), i / map.getWidth(), (char) tile));
  }

  private int percentOfTiles(double percent) {
    return (int) (map.getWidth() * map.getHeight() * percent / 100);
  }

  @Test
  void bareGroundIsAllLand() {
    assertThat(TerrainShares.ofTiles(map)).isEqualTo(new TerrainShares(0, 0, 100));
  }

  @Test
  void countsRiverChannelAndShoreTilesAsWater() {
    fill(0, percentOfTiles(10), RIVER);
    fill(percentOfTiles(10), percentOfTiles(8), WOODS_LOW - 1);

    assertThat(TerrainShares.ofTiles(map)).isEqualTo(new TerrainShares(18, 0, 82));
  }

  @Test
  void countsWoodsAsForest() {
    fill(0, percentOfTiles(5), WOODS_LOW);
    fill(percentOfTiles(5), percentOfTiles(6), WOODS_HIGH);

    assertThat(TerrainShares.ofTiles(map)).isEqualTo(new TerrainShares(0, 11, 89));
  }

  @Test
  void neverExceedsOneHundredPercentByRounding() {
    fill(0, percentOfTiles(50.5), RIVER);
    fill(percentOfTiles(50.5), percentOfTiles(49.5), WOODS_LOW);

    assertThat(TerrainShares.ofTiles(map)).isEqualTo(new TerrainShares(51, 49, 0));
  }

  @Test
  void addsUpToOneHundredForGeneratedMaps() {
    MapGenerator generator = new MapGenerator(map, city.getRandom(), city.getMapEvents());

    assertThat(IntStream.range(0, 20))
        .allMatch(seed -> {
          generator.generateNewCity(seed);
          TerrainShares shares = TerrainShares.ofTiles(map);
          return shares.water() + shares.forest() + shares.land() == 100;
        });
  }
}
