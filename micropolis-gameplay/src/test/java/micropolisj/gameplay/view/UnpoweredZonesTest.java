package micropolisj.gameplay.view;

import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.ROADS;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class UnpoweredZonesTest {

  private final CityMap map = TownFixture.flatParts(1).getMap();

  @Test
  void findsTheCentersOfTheDarkZonesRowByRow() {
    map.setTile(30, 10, RESCLR);
    map.setTile(5, 20, RESCLR);
    map.setTile(10, 10, RESCLR);

    assertThat(UnpoweredZones.centers(map))
        .containsExactly(
            new CityLocation(10, 10), new CityLocation(30, 10), new CityLocation(5, 20));
  }

  @Test
  void leavesOutZonesWithPowerAndOtherTiles() {
    map.setTile(10, 10, RESCLR);
    map.setTilePower(10, 10, /* power= */ true);
    map.setTile(12, 10, ROADS);

    assertThat(UnpoweredZones.centers(map)).isEmpty();
  }
}
