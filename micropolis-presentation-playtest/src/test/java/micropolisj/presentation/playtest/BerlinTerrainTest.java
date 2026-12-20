package micropolisj.presentation.playtest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import java.awt.Point;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.generation.TerrainSketch;
import org.junit.jupiter.api.Test;

/** The terrain sketch of inner Berlin (docs/BERLIN.md). */
class BerlinTerrainTest {

  private static final Path SKETCH = Path.of("src/test/resources/berlin/terrain.txt");

  @Test
  void theSketchParses() throws IOException {
    List<String> lines = Files.readAllLines(SKETCH);

    assertThatCode(() -> TerrainSketch.parse(lines)).doesNotThrowAnyException();
  }

  @Test
  void theSpreeRunsFromTheWesternToTheEasternEdge() throws IOException {
    List<String> lines = Files.readAllLines(SKETCH);

    assertThat(waterReachableFromTheWest(lines)).anyMatch(tile -> tile.x == 119);
  }

  private static Set<Point> waterReachableFromTheWest(List<String> lines) {
    Deque<Point> open = new ArrayDeque<>();
    for (int y = 0; y < lines.size(); y++) {
      open.add(new Point(0, y));
    }
    Set<Point> water = new HashSet<>();
    while (!open.isEmpty()) {
      Point tile = open.pop();
      if (isWater(lines, tile) && water.add(tile)) {
        open.add(new Point(tile.x + 1, tile.y));
        open.add(new Point(tile.x - 1, tile.y));
        open.add(new Point(tile.x, tile.y + 1));
        open.add(new Point(tile.x, tile.y - 1));
      }
    }
    return water;
  }

  private static boolean isWater(List<String> lines, Point tile) {
    return tile.y >= 0
        && tile.y < lines.size()
        && tile.x >= 0
        && tile.x < lines.get(tile.y).length()
        && lines.get(tile.y).charAt(tile.x) == '~';
  }
}
