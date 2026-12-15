package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.HPOWER;
import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.LVPOWER;
import static micropolisj.foundation.map.TileConstants.VPOWER;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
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
