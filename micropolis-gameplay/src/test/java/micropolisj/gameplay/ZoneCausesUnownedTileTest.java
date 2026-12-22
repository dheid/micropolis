package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.FOOTBALLGAME1;
import static micropolisj.foundation.map.TileConstants.FOOTBALLGAME2;
import static micropolisj.foundation.map.TileConstants.FOUNTAIN;
import static micropolisj.foundation.map.TileConstants.HOUSE;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

/** Tiles that stand in a building without being one of its own pictures. */
class ZoneCausesUnownedTileTest {

  private static final int X = 10;
  private static final int Y = 10;

  private final City city = new City(TownFixture.flatParts(1));

  @Test
  void doesNotBlamePowerOnTheFieldOfAPoweredStadium() {
    buildPowered(MicropolisTool.STADIUM);
    city.getCityMap().setTile(X + 1, Y, FOOTBALLGAME1);

    assertThat(causesAt(X + 1, Y)).doesNotContain(ZoneCause.NO_POWER);
  }

  @Test
  void blamesPowerOnTheFieldOfADarkStadium() {
    TownFixture.buildOk(city, MicropolisTool.STADIUM, X, Y);
    city.getCityMap().setTile(X + 1, Y + 1, FOOTBALLGAME2);

    assertThat(causesAt(X + 1, Y + 1)).contains(ZoneCause.NO_POWER);
  }

  @Test
  void doesNotBlamePowerOnAHouseOfAPoweredZone() {
    buildPowered(MicropolisTool.RESIDENTIAL);
    city.getCityMap().setTile(X - 1, Y - 1, HOUSE);

    assertThat(causesAt(X - 1, Y - 1)).doesNotContain(ZoneCause.NO_POWER);
  }

  @Test
  void blamesPowerOnAHouseOfADarkZone() {
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);
    city.getCityMap().setTile(X - 1, Y - 1, HOUSE);

    assertThat(causesAt(X - 1, Y - 1)).contains(ZoneCause.NO_POWER);
  }

  @Test
  void doesNotBlamePowerOnAFountain() {
    city.getCityMap().setTile(X, Y, FOUNTAIN);

    assertThat(causesAt(X, Y)).doesNotContain(ZoneCause.NO_POWER);
  }

  private void buildPowered(MicropolisTool tool) {
    TownFixture.buildOk(city, tool, X, Y);
    city.getCityMap().setTilePower(X, Y, /* power= */ true);
  }

  private List<ZoneCause> causesAt(int x, int y) {
    return city.getZoneQuery().statusAt(x, y).getCauses();
  }
}
