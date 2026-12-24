package micropolisj.presentation.client.district;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DistrictBordersTest {

  private static int districtsBesideAColumnOf(char tile) {
    return Districts.divide(new DistrictMap(20, 20).column(10, tile)).count();
  }

  @ParameterizedTest
  @ValueSource(
      chars = {
        TileConstants.CHANNEL,
        TileConstants.RIVEDGE,
        TileConstants.HRAIL,
        TileConstants.LHRAIL,
        TileConstants.RAILHPOWERV,
        TileConstants.HRAILROAD, // a road crossing a rail
        TileConstants.HBRIDGE,
        TileConstants.VBRIDGE,
        TileConstants.HBRIDGE + 16, // a bridge with light traffic
        TileConstants.VBRIDGE + 80, // a bridge with heavy traffic
        TileConstants.BRWH,
        TileConstants.HBRDG0,
        TileConstants.VBRDG3,
        TileConstants.HPOWER // a power line over water
      })
  void isABorder(char tile) {
    assertThat(districtsBesideAColumnOf(tile)).isEqualTo(2);
  }

  @ParameterizedTest
  @ValueSource(
      chars = {
        TileConstants.ROADS,
        TileConstants.ROADS + 16, // a road with traffic
        TileConstants.HROADPOWER,
        TileConstants.FLOOD,
        TileConstants.WOODS
      })
  void isNoBorder(char tile) {
    assertThat(districtsBesideAColumnOf(tile)).isEqualTo(1);
  }
}
