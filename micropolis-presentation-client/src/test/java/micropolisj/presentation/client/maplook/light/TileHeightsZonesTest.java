package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.FIRESTATION;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.RZB;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TileHeightsZonesTest {
  // the tile of a zone, which has nine tiles per density, with the center on the fifth
  private static final int TILES_PER_ZONE = 9;

  @Test
  void raisesATopResidentialZoneOverALowOne() {
    int low = RZB;
    int top = RZB + 3 * TILES_PER_ZONE;

    assertThat(TileHeights.heightOf(top)).isGreaterThan(TileHeights.heightOf(low));
  }

  @Test
  void raisesTheNextCityValueOfZonesFromTheLowestDensityAgain() {
    int lowOfNextValue = RZB + 4 * TILES_PER_ZONE;

    assertThat(TileHeights.heightOf(lowOfNextValue)).isEqualTo(TileHeights.heightOf(RZB));
  }

  @Test
  void raisesATopCommercialZoneOverALowOne() {
    int top = CZB + 4 * TILES_PER_ZONE;

    assertThat(TileHeights.heightOf(top)).isGreaterThan(TileHeights.heightOf(CZB));
  }

  @Test
  void raisesATopIndustrialZoneOverALowOne() {
    int top = IZB + 3 * TILES_PER_ZONE;

    assertThat(TileHeights.heightOf(top)).isGreaterThan(TileHeights.heightOf(IZB));
  }

  @Test
  void raisesATileAtTheEdgeOfAZoneAsHighAsItsCenter() {
    int topCenter = CZB + 4 * TILES_PER_ZONE;

    assertThat(TileHeights.heightOf(topCenter - 4)).isEqualTo(TileHeights.heightOf(topCenter));
  }

  @Test
  void raisesAHospitalOverAHouse() {
    assertThat(TileHeights.heightOf(HOSPITAL)).isGreaterThan(TileHeights.heightOf(HOUSE));
  }

  @Test
  void raisesAFireStationOverAHouse() {
    assertThat(TileHeights.heightOf(FIRESTATION)).isGreaterThan(TileHeights.heightOf(HOUSE));
  }
}
