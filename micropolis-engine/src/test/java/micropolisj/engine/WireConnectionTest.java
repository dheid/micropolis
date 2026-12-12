package micropolisj.engine;

import static micropolisj.engine.TileConstants.HPOWER;
import static micropolisj.engine.TileConstants.LHPOWER;
import static micropolisj.engine.TileConstants.LVPOWER;
import static micropolisj.engine.TileConstants.VPOWER;
import static org.assertj.core.api.Assertions.assertThat;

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
