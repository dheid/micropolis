package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import micropolisj.foundation.map.CityDimension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ZoneAtMapBorderTest {

  private static final CityDimension SIZE = new CityDimension(4, 4);
  private static final char COAL_SMOKESTACK = 747;
  private static final char COAL_SMOKESTACK_POWERED = 916;
  private static final char STADIUM_GAME = 832;
  private static final char STADIUM_GAME_SHUT_DOWN = 711;

  private final CityParts parts = TownFixture.flatParts(1);

  @ParameterizedTest
  @CsvSource({"0,0", "119,0", "0,99", "119,99"})
  void poweringZoneInMapCornerIgnoresCellsOutsideTheMap(int x, int y) {
    assertThatNoException().isThrownBy(() -> parts.getZones().power(x, y, SIZE));
  }

  @ParameterizedTest
  @CsvSource({"0,0", "119,0", "0,99", "119,99"})
  void shuttingDownZoneInMapCornerIgnoresCellsOutsideTheMap(int x, int y) {
    assertThatNoException().isThrownBy(() -> parts.getZones().shutdown(x, y, SIZE));
  }

  @Test
  void poweringZoneAtMapBorderStillPowersCellsInsideTheMap() {
    parts.getMap().setTile(1, 9, COAL_SMOKESTACK);

    parts.getZones().power(0, 10, SIZE);

    assertThat(parts.getMap().getTile(1, 9)).isEqualTo(COAL_SMOKESTACK_POWERED);
  }

  @Test
  void shuttingDownZoneAtMapBorderStillShutsDownCellsInsideTheMap() {
    parts.getMap().setTile(1, 9, STADIUM_GAME);

    parts.getZones().shutdown(0, 10, SIZE);

    assertThat(parts.getMap().getTile(1, 9)).isEqualTo(STADIUM_GAME_SHUT_DOWN);
  }
}
