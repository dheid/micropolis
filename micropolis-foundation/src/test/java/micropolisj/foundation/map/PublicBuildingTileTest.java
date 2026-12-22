package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The tiles of a hospital, a church and a stadium. */
class PublicBuildingTileTest {

  @Test
  void theTilesOfAHospitalAndAChurchAreOnes() {
    assertThat(TileConstants.isPublicBuilding(TileConstants.HOSPITAL)).isTrue();
  }

  @Test
  void theCornerOfAFullStadiumIsOne() {
    assertThat(TileConstants.isPublicBuilding(810)).isTrue();
  }

  @Test
  void theCornerOfAChurchIsOne() {
    assertThat(TileConstants.isPublicBuilding(422)).isTrue();
  }

  @Test
  void aCommercialZoneIsNot() {
    assertThat(TileConstants.isPublicBuilding(TileConstants.COMBASE)).isFalse();
  }

  @Test
  void aNuclearPlantIsNot() {
    assertThat(TileConstants.isPublicBuilding(811)).isFalse();
  }
}
