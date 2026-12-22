package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** The map keeps tile numbers above the ten bits of the classic file layout. */
class ModernTileMapTest {
  private static final char MODERN = 1024;

  private final CityMap map = new City(new Random(1)).getCityMap();

  @Test
  void keepsTheNumberWithoutPower() {
    map.setTile(5, 5, MODERN);

    assertThat(map.getTile(5, 5)).isEqualTo(MODERN);
  }

  @Test
  void keepsTheNumberWithPower() {
    map.setTile(5, 5, MODERN);
    map.setTilePower(5, 5, /* power= */ true);

    assertThat(map.getTile(5, 5)).isEqualTo(MODERN);
  }

  @Test
  void leavesNoBitOfTheNumberWhenTheKindChanges() {
    map.setTile(5, 5, MODERN);

    map.replaceTileKeepingFlags(5, 5, TileConstants.DIRT);

    assertThat(map.getTile(5, 5)).isEqualTo(TileConstants.DIRT);
  }

  @Test
  void keepsTheNumberWhileAnimating() {
    map.setTile(5, 5, MODERN);

    map.animate();

    assertThat(map.getTile(5, 5)).isEqualTo(MODERN);
  }
}
