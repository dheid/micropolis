package micropolisj.engine.tool;

import static micropolisj.engine.map.TileConstants.HPOWER;
import static micropolisj.engine.map.TileConstants.LHPOWER;
import static micropolisj.engine.map.TileConstants.LVPOWER;
import static micropolisj.engine.map.TileConstants.VPOWER;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;

/** Which neighbors a power line reaches, so that new wire joins it correctly. */
class WireConnectionTest {

  @Test
  void horizontalLineOnLandConnectsSideways() {
    assertThat(TileConstants.wireConnectsEast(LHPOWER)).isTrue();
  }

  @Test
  void verticalLineOnLandConnectsUpAndDown() {
    assertThat(TileConstants.wireConnectsNorth(LVPOWER)).isTrue();
  }

  @Test
  void underwaterHorizontalLineDoesNotConnectSideways() {
    assertThat(TileConstants.wireConnectsWest(HPOWER)).isFalse();
  }

  @Test
  void underwaterVerticalLineDoesNotConnectDownwards() {
    assertThat(TileConstants.wireConnectsSouth(VPOWER)).isFalse();
  }
}
