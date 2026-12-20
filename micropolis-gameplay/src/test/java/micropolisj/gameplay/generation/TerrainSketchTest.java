package micropolisj.gameplay.generation;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class TerrainSketchTest {
  private static final String LAND = ".".repeat(120);

  private final List<String> lines = new ArrayList<>(Collections.nCopies(100, LAND));

  @Test
  void acceptsAHundredLinesOfTheThreeKinds() {
    lines.set(0, "~T.".repeat(40));

    assertThatCode(() -> TerrainSketch.parse(lines)).doesNotThrowAnyException();
  }

  @Test
  void rejectsAMissingLine() {
    lines.remove(99);

    assertThatThrownBy(() -> TerrainSketch.parse(lines))
        .isInstanceOf(InvalidTerrainSketchException.class)
        .hasMessage("line 100, column 1: expected 100 lines, got 99");
  }

  @Test
  void rejectsASuperfluousLine() {
    lines.add(LAND);

    assertThatThrownBy(() -> TerrainSketch.parse(lines))
        .hasMessage("line 101, column 1: expected 100 lines, got 101");
  }

  @Test
  void rejectsAShortLine() {
    lines.set(2, ".".repeat(119));

    assertThatThrownBy(() -> TerrainSketch.parse(lines))
        .hasMessage("line 3, column 120: expected 120 characters, got 119");
  }

  @Test
  void rejectsALongLine() {
    lines.set(0, ".".repeat(121));

    assertThatThrownBy(() -> TerrainSketch.parse(lines))
        .hasMessage("line 1, column 121: expected 120 characters, got 121");
  }

  @Test
  void rejectsAnUnknownCharacter() {
    lines.set(4, "......X" + ".".repeat(113));

    assertThatThrownBy(() -> TerrainSketch.parse(lines))
        .hasMessage("line 5, column 7: unknown character 'X', expected '~', 'T' or '.'");
  }
}
