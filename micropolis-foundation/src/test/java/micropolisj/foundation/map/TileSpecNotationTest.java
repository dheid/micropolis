package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Test;

class TileSpecNotationTest {

  private static TileSpec parse(String spec) {
    return TileSpec.parse(1, "7", spec, new Properties());
  }

  @Test
  void quotedValuesMayContainSpaces() {
    assertThat(parse("img (note=\"two words\")").getAttribute("note")).isEqualTo("two words");
  }

  @Test
  void isPrintedWithItsName() {
    assertThat(parse("img")).hasToString("{tile:7}");
  }

  @Test
  void hasNoSizeWithoutBeingABuilding() {
    assertThat(parse("img").getBuildingSize()).isNull();
  }

  @Test
  void rejectsAnIncompleteBuildingPart() {
    TileSpec spec = parse("img (building-part=\"0,1\")");

    assertThatThrownBy(() -> new TileReferences(Map.of()).resolve(spec))
        .hasMessageContaining("building-part");
  }

  @Test
  void numberedTilesComeBeforeNamedOnes() {
    assertThat(TileSpec.generateTileNames(Map.of("0", "", "1", "", "house", "")))
        .containsExactly("0", "1", "house");
  }
}
