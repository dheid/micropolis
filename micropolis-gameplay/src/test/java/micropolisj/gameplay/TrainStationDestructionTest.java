package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** The tiles around a train station are destroyed like those of a classic building (#1145). */
class TrainStationDestructionTest {

  private static final char CORNER = TileConstants.TRAIN_STATION - 4;

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();

  TrainStationDestructionTest() {
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        map.setTile(x, y, CORNER);
      }
    }
  }

  private long intact() {
    long count = 0;
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        count += map.getTile(x, y) == CORNER ? 1 : 0;
      }
    }
    return count;
  }

  private long all() {
    return (long) map.getWidth() * map.getHeight();
  }

  @Test
  void canBeSetOnFireByTheFireDisaster() {
    parts.getDisasters().fire();

    assertThat(intact()).isLessThan(all());
  }

  @Test
  void isShakenDownByAnEarthquake() {
    parts.getDisasters().earthquake();

    assertThat(intact()).isLessThan(all());
  }

  @Test
  void canCatchFireByChance() {
    assertThat(TileConstants.isArsonable(CORNER)).isTrue();
  }
}
