package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.CHURCH;
import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.POLICESTATION;
import static micropolisj.foundation.map.TileConstants.PORT;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.RZB;
import static micropolisj.foundation.map.TileConstants.STADIUM;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class EmptyZonesTest {

  @ParameterizedTest
  @CsvSource({
    (int) RZB + ", " + (int) RESCLR,
    (int) RESCLR + ", " + (int) RESCLR,
    (int) HOSPITAL + ", " + (int) RESCLR,
    (int) CHURCH + ", " + (int) RESCLR,
    (int) CZB + ", " + (int) COMCLR,
    (int) COMCLR + ", " + (int) COMCLR,
    (int) IZB + ", " + (int) INDCLR,
    (int) INDCLR + ", " + (int) INDCLR
  })
  void givesTheEmptyZoneOfAZoneCenter(int center, int empty) {
    assertThat(EmptyZones.centerFor(center)).hasValue(empty);
  }

  /** Stations, ports and the stadium are no zones; neither is a tile beside a center. */
  @ParameterizedTest
  @ValueSource(ints = {DIRT, POLICESTATION, PORT, STADIUM, RZB - 1, COMCLR + 1})
  void givesNoEmptyZoneForAnyOtherTile(int tile) {
    assertThat(EmptyZones.centerFor(tile)).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(ints = {RESCLR, COMCLR, INDCLR})
  void knowsTheCentersOfTheEmptyZones(int center) {
    assertThat(EmptyZones.isEmptyCenter(center)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(ints = {RZB, HOSPITAL, CZB, IZB, DIRT, RESCLR - 1})
  void takesNoOtherTileForAnEmptyCenter(int tile) {
    assertThat(EmptyZones.isEmptyCenter(tile)).isFalse();
  }
}
