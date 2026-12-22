package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Properties;
import org.junit.jupiter.api.Test;

/** The classic tile that stands in for a tile of the modern mode in the classic file layout. */
class StandInTileTest {

  private static TileSpec parse(String spec) {
    return TileSpec.parse(1024, "1024", spec, new Properties());
  }

  @Test
  void readsTheStandInOfItsLine() {
    assertThat(parse("terrain@0,0 (standin=66)").getStandIn()).isEqualTo(66);
  }

  @Test
  void standsInAsDirtWithoutTheAttribute() {
    assertThat(parse("terrain@0,0").getStandIn()).isEqualTo(TileConstants.DIRT);
  }

  @Test
  void letsDirtStandInForANumberWithoutATile() {
    assertThat(TileConstants.standInOf(1024)).isEqualTo(TileConstants.DIRT);
  }
}
