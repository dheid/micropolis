package micropolisj.presentation.client.maplook.light;

import static micropolisj.foundation.map.TileConstants.AIRPORT;
import static micropolisj.foundation.map.TileConstants.FOOTBALLGAME1;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static micropolisj.foundation.map.TileConstants.RZB;
import static micropolisj.foundation.map.TileConstants.STADIUM;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TileHeightsLandmarksTest {
  // the tile of a zone, which has nine tiles per density, with the center on the fifth
  private static final int TILES_PER_ZONE = 9;
  // the control tower of the airport, the tile at the top of its third column
  private static final int AIRPORT_TOWER = 711;
  // a tile of the coal power plant that smokes, which replaces its tile at the top
  private static final int COAL_SMOKE = 916;
  // the first tile of an industrial zone that smokes
  private static final int INDUSTRIAL_SMOKE = 900;
  // the radar of the airport that turns
  private static final int RADAR = 832;

  @Test
  void raisesAPowerPlantOverATopResidentialZone() {
    int top = RZB + 3 * TILES_PER_ZONE;

    assertThat(TileHeights.heightOf(POWERPLANT)).isGreaterThan(TileHeights.heightOf(top));
  }

  @Test
  void raisesANuclearPowerPlantOverACoalPowerPlant() {
    assertThat(TileHeights.heightOf(NUCLEAR)).isGreaterThan(TileHeights.heightOf(POWERPLANT));
  }

  @Test
  void raisesTheStadiumOverATopResidentialZone() {
    int top = RZB + 3 * TILES_PER_ZONE;

    assertThat(TileHeights.heightOf(STADIUM)).isGreaterThan(TileHeights.heightOf(top));
  }

  @Test
  void keepsTheHeightOfAPowerPlantWhereItsChimneySmokes() {
    assertThat(TileHeights.heightOf(COAL_SMOKE)).isEqualTo(TileHeights.heightOf(POWERPLANT));
  }

  @Test
  void keepsTheHeightOfAFactoryWhereItsChimneySmokes() {
    int factory = IZB + 6 * TILES_PER_ZONE;

    assertThat(TileHeights.heightOf(INDUSTRIAL_SMOKE)).isEqualTo(TileHeights.heightOf(factory));
  }

  @Test
  void keepsTheHeightOfTheStadiumWhereAGameIsPlayed() {
    assertThat(TileHeights.heightOf(FOOTBALLGAME1)).isEqualTo(TileHeights.heightOf(STADIUM));
  }

  @Test
  void raisesTheControlTowerOfTheAirportOverTheAirport() {
    assertThat(TileHeights.heightOf(AIRPORT_TOWER)).isGreaterThan(TileHeights.heightOf(AIRPORT));
  }

  @Test
  void keepsTheHeightOfTheControlTowerWhereTheRadarTurns() {
    assertThat(TileHeights.heightOf(RADAR)).isEqualTo(TileHeights.heightOf(AIRPORT_TOWER));
  }

  @Test
  void raisesTheTowerOverAStadium() {
    assertThat(TileHeights.heightOf(AIRPORT_TOWER)).isGreaterThan(TileHeights.heightOf(STADIUM));
  }
}
