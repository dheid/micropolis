package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The population levels the census reads from the centers of grown zones. */
class ZonePopulationTest {

  @Test
  void aSmallResidentialZoneHousesSixteen() {
    assertThat(TileConstants.residentialZonePop(RZB)).isEqualTo(16);
  }

  @Test
  void theFirstCommercialZoneLevelIsOne() {
    assertThat(TileConstants.commercialZonePop(CZB)).isOne();
  }

  @Test
  void theFirstIndustrialZoneLevelIsOne() {
    assertThat(TileConstants.industrialZonePop(IZB)).isOne();
  }
}
