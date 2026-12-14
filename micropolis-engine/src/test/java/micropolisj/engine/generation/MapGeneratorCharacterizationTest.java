package micropolisj.engine.generation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Random;
import java.util.stream.LongStream;
import micropolisj.engine.Micropolis;
import org.junit.jupiter.api.Test;

/** Pins the generated terrain of many seeds, islands included. */
class MapGeneratorCharacterizationTest {
  private static final int SEEDS = 500;

  @Test
  void generatesTheSameTerrainForEverySeed() {
    Micropolis city = new Micropolis(new Random(1));
    MapGenerator generator =
        new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents());

    long digest =
        LongStream.range(0, SEEDS)
            .reduce(
                0,
                (hash, seed) -> {
                  generator.generateNewCity(seed);
                  return 31 * hash + Arrays.deepHashCode(city.getCityMap().getTiles());
                });

    assertThat(digest).isEqualTo(-8_029_992_102_819_595_798L);
  }
}
