package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The zone queries front ends use to color their overview maps. */
class TileZonesTest {
  private static final int UNKNOWN_TILE = TileConstants.LOMASK;

  @ParameterizedTest
  @ValueSource(ints = {RESCLR, RESCLR + 1, HOSPITAL})
  void recognizesResidentialZones(int tile) {
    assertThat(TileConstants.isResidentialZoneAny(tile)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {COMCLR, DIRT})
  void rejectsOtherTilesAsResidentialZones(int tile) {
    assertThat(TileConstants.isResidentialZoneAny(tile)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {COMCLR})
  void recognizesCommercialZones(int tile) {
    assertThat(TileConstants.isCommercialZone(tile)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {RESCLR, INDCLR})
  void rejectsOtherTilesAsCommercialZones(int tile) {
    assertThat(TileConstants.isCommercialZone(tile)).isFalse();
  }

  @ParameterizedTest
  @ValueSource(ints = {INDCLR, INDCLR - 1})
  void recognizesIndustrialZones(int tile) {
    assertThat(TileConstants.isIndustrialZone(tile)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {RESCLR, COMCLR})
  void rejectsOtherTilesAsIndustrialZones(int tile) {
    assertThat(TileConstants.isIndustrialZone(tile)).isFalse();
  }

  @Test
  void findsNoResidentialZoneForAnUnknownTile() {
    assertThat(TileConstants.isResidentialZoneAny(UNKNOWN_TILE)).isFalse();
  }

  @Test
  void findsNoCommercialZoneForAnUnknownTile() {
    assertThat(TileConstants.isCommercialZone(UNKNOWN_TILE)).isFalse();
  }

  @Test
  void findsNoIndustrialZoneForAnUnknownTile() {
    assertThat(TileConstants.isIndustrialZone(UNKNOWN_TILE)).isFalse();
  }

  @Test
  void countsEveryTileOfABuildingAsItsZone() {
    // the tile next to the center of an empty commercial zone
    assertThat(TileConstants.isCommercialZone(COMCLR + 1)).isTrue();
  }
}
