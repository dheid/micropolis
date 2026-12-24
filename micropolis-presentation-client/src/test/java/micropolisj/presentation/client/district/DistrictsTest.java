package micropolisj.presentation.client.district;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

class DistrictsTest {

  private final Districts cutByRiver =
      Districts.divide(new DistrictMap(20, 20).column(10, TileConstants.RIVER));

  @Test
  void numbersTheDistrictsInTheOrderTheRowsMeetThem() {
    assertThat(new int[] {cutByRiver.districtAt(0, 0), cutByRiver.districtAt(19, 19)})
        .containsExactly(1, 2);
  }

  @Test
  void leavesTheBorderWithoutDistrict() {
    assertThat(cutByRiver.districtAt(10, 5)).isZero();
  }

  @Test
  void countsTheDistrictsOnBothSidesOfARiver() {
    assertThat(cutByRiver.count()).isEqualTo(2);
  }

  @Test
  void givesARegionOfSixtyThreeTilesNoNumber() {
    DistrictMap map = new DistrictMap(8, 8).tile(7, 7, TileConstants.RIVER);

    assertThat(Districts.divide(map).districtAt(0, 0)).isZero();
  }

  @Test
  void givesARegionOfSixtyFourTilesANumber() {
    assertThat(Districts.divide(new DistrictMap(8, 8)).districtAt(7, 7)).isEqualTo(1);
  }

  @Test
  void doesNotSpendANumberOnASmallRegion() {
    DistrictMap map = new DistrictMap(20, 20).column(3, TileConstants.RIVER);

    assertThat(Districts.divide(map).districtAt(19, 0)).isEqualTo(1);
  }

  @Test
  void doesNotConnectLandAcrossACorner() {
    DistrictMap map = new DistrictMap(16, 16);
    for (int i = 0; i < 16; i++) {
      map.tile(i, i, TileConstants.RIVER);
    }

    assertThat(Districts.divide(map).count()).isEqualTo(2);
  }

  @Test
  void fillsAWholeMapOfLandAsOneDistrict() {
    assertThat(Districts.divide(new DistrictMap(120, 100)).districtAt(119, 99)).isEqualTo(1);
  }

  @Test
  void refusesAPlaceOutsideTheMap() {
    assertThatIllegalArgumentException().isThrownBy(() -> cutByRiver.districtAt(20, 0));
  }
}
