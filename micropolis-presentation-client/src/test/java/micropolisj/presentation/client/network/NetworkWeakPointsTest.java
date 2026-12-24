package micropolisj.presentation.client.network;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** The search in any network, on maps as large as those of the game. */
class NetworkWeakPointsTest {
  private static final int WIDTH = 120;
  private static final int HEIGHT = 100;

  /** The rows of the winding line, every second one of the map, and the bends between them. */
  private static final int LINE_ROWS = 46;

  /**
   * All tiles of the winding line but the first three, next to which the plant feeds the line too,
   * and the last eight, which lie along the zones, and with the 45 bends.
   */
  private static final int WEAK_TILES = LINE_ROWS * WIDTH - 3 - 8 + 45;

  /**
   * One line that winds over the whole map, from a plant at its start to three zones at its end:
   * the longest path a search can take, which must not exhaust the stack.
   */
  private static PowerMap windingLine() {
    PowerMap map = new PowerMap(WIDTH, HEIGHT).plant(1, 1);
    for (int row = 0; row < LINE_ROWS; row++) {
      int ypos = 4 + 2 * row;
      map.wire(0, ypos, WIDTH - 1, ypos);
      if (row > 0) {
        int bend = row % 2 == 0 ? 0 : WIDTH - 1;
        map.wire(bend, ypos - 1, bend, ypos - 1);
      }
    }
    return map.zones(3, 1, HEIGHT - 4);
  }

  @Test
  void followsALineThatWindsOverTheWholeMap() {
    assertThat(NetworkWeakPoints.ofPower().find(windingLine()))
        .extracting(section -> section.tiles().size())
        .containsExactly(WEAK_TILES);
  }

  @Test
  void searchesAMapFullOfConductingTiles() {
    PowerMap map = new PowerMap(WIDTH, HEIGHT).wire(0, 0, WIDTH - 1, HEIGHT - 1).plant(1, 1);

    assertThat(NetworkWeakPoints.ofPower().find(map)).isEmpty();
  }

  @Test
  void takesTheSourceItIsGiven() {
    PowerMap map = new PowerMap(30, 10).wire(0, 5, 9, 5).zones(3, 11, 5);
    NetworkSource start = city -> List.of(new CityLocation(0, 5), new CityLocation(1, 5));

    assertThat(new NetworkWeakPoints(TileConstants::isConductive, start).find(map))
        .extracting(section -> section.tiles().size())
        .containsExactly(9);
  }
}
