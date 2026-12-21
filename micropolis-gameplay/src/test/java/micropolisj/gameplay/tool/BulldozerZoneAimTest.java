package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.TINYEXP;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** The bulldozer clears a zone from any of its tiles, not only from its center. */
class BulldozerZoneAimTest {

  private static final int X = 30;
  private static final int Y = 30;
  private static final int BUILT_UP_FIRST_MEMBER = 261;

  private static City cityWithZone(MicropolisTool zone) {
    City city = TownFixture.flatCity(1);
    TownFixture.buildOk(city, zone, X, Y);
    return city;
  }

  private static int rubbleTiles(City city) {
    return TownFixture.countTiles(city, TINYEXP, TINYEXP + 2);
  }

  private static ToolStroke stroke(City city, int fromX, int fromY, int toX, int toY) {
    ToolStroke stroke = MicropolisTool.BULLDOZER.beginStroke(city.getToolTarget(), fromX, fromY);
    stroke.dragTo(toX, toY);
    return stroke;
  }

  @Test
  void clearsAZoneFromAnEdgeTile() {
    City city = cityWithZone(MicropolisTool.RESIDENTIAL);

    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, X, Y - 1);

    assertThat(rubbleTiles(city)).isEqualTo(9);
  }

  @Test
  void clearsAZoneFromACornerTile() {
    City city = cityWithZone(MicropolisTool.COMMERCIAL);

    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, X + 1, Y + 1);

    assertThat(rubbleTiles(city)).isEqualTo(9);
  }

  @Test
  void clearsABuiltUpZoneFromACornerTile() {
    City city = TownFixture.flatCity(1);
    for (int i = 0; i < 9; i++) {
      city.getCityMap().setTile(X - 1 + i % 3, Y - 1 + i / 3, (char) (BUILT_UP_FIRST_MEMBER + i));
    }

    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, X - 1, Y - 1);

    assertThat(rubbleTiles(city)).isEqualTo(9);
  }

  @Test
  void clearsAFourByFourBuildingFromACornerTile() {
    City city = cityWithZone(MicropolisTool.POWERPLANT);

    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, X + 2, Y + 2);

    assertThat(rubbleTiles(city)).isEqualTo(16);
  }

  @Test
  void clearsAZoneThatAnAreaCoversOnlyPartly() {
    City city = cityWithZone(MicropolisTool.INDUSTRIAL);

    stroke(city, X - 3, Y - 3, X - 1, Y - 1).apply();

    assertThat(rubbleTiles(city)).isEqualTo(9);
  }
}
