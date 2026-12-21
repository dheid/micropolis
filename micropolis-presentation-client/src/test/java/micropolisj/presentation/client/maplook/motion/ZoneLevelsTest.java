package micropolisj.presentation.client.maplook.motion;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** The level of a zone and the change of it, read from the tile of the center. */
class ZoneLevelsTest {
  private static final int TILES_PER_ZONE = 9;
  private static final int NEXT_DENSITY_RES = TileConstants.RZB + TILES_PER_ZONE;
  private static final int NEXT_DENSITY_COM = TileConstants.CZB + TILES_PER_ZONE;
  private static final int NEXT_DENSITY_IND = TileConstants.IZB + TILES_PER_ZONE;

  @Test
  void aResidentialZoneThatGrowsToTheNextDensityGrew() {
    assertThat(ZoneLevels.changeBetween(TileConstants.RZB, NEXT_DENSITY_RES))
        .isEqualTo(ZoneChange.GREW);
  }

  @Test
  void aResidentialZoneThatShrinksToTheLowerDensityDeclined() {
    assertThat(ZoneLevels.changeBetween(NEXT_DENSITY_RES, TileConstants.RZB))
        .isEqualTo(ZoneChange.DECLINED);
  }

  @Test
  void anEmptyResidentialZoneThatGetsABuildingGrew() {
    assertThat(ZoneLevels.changeBetween(TileConstants.RESCLR, TileConstants.RZB))
        .isEqualTo(ZoneChange.GREW);
  }

  @Test
  void aCommercialZoneThatGrowsGrew() {
    assertThat(ZoneLevels.changeBetween(TileConstants.CZB, NEXT_DENSITY_COM))
        .isEqualTo(ZoneChange.GREW);
  }

  @Test
  void anIndustrialZoneThatShrinksDeclined() {
    assertThat(ZoneLevels.changeBetween(NEXT_DENSITY_IND, TileConstants.IZB))
        .isEqualTo(ZoneChange.DECLINED);
  }

  @Test
  void aZoneThatBecomesRubbleStaysTheSame() {
    assertThat(ZoneLevels.changeBetween(NEXT_DENSITY_RES, TileConstants.RUBBLE))
        .isEqualTo(ZoneChange.SAME);
  }

  @Test
  void aZoneThatChangesItsKindStaysTheSame() {
    assertThat(ZoneLevels.changeBetween(TileConstants.RZB, NEXT_DENSITY_COM))
        .isEqualTo(ZoneChange.SAME);
  }

  @Test
  void aTileThatIsNoZoneChangesNothing() {
    assertThat(ZoneLevels.changeBetween(TileConstants.DIRT, TileConstants.RUBBLE))
        .isEqualTo(ZoneChange.SAME);
  }

  @Test
  void rubbleHasNoLevel() {
    assertThat(ZoneLevels.levelOf(TileConstants.RUBBLE)).isEqualTo(ZoneLevels.NO_LEVEL);
  }

  @Test
  void aDenserZoneHasAHigherLevel() {
    assertThat(ZoneLevels.levelOf(NEXT_DENSITY_RES))
        .isGreaterThan(ZoneLevels.levelOf(TileConstants.RZB));
  }
}
