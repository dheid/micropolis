package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.ROADS;
import static micropolisj.foundation.map.TileConstants.WIDE_ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The fire disaster breaks out on a wide road as on a normal one (#1144). */
class WideRoadFireTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();

  private void pave(char road) {
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        map.setTile(x, y, road);
      }
    }
  }

  private long burning() {
    long count = 0;
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        int tile = map.getTile(x, y);
        count += tile >= TileConstants.FIRE && tile < TileConstants.ROADBASE ? 1 : 0;
      }
    }
    return count;
  }

  @ParameterizedTest
  @ValueSource(chars = {ROADS, WIDE_ROADS})
  void breaksOutOnARoadOfEitherWidth(char road) {
    pave(road);
    parts.getDisasters().fire();

    assertThat(burning()).isEqualTo(1);
  }
}
