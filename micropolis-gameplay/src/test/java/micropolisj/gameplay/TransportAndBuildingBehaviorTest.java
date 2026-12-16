package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.Set;
import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.foundation.view.SpriteView;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.ToolStroke;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Airports, seaports, drawbridges, hospitals and churches over many simulation steps. */
class TransportAndBuildingBehaviorTest {

  private static Set<SpriteKind> spritesSeen(City city, int ticks) {
    Set<SpriteKind> seen = EnumSet.noneOf(SpriteKind.class);
    for (int i = 0; i < ticks; i++) {
      city.getSimulation().step().animate();
      for (SpriteView sprite : city.getMapSource().sprites().get()) {
        seen.add(sprite.getKind());
      }
    }
    return seen;
  }

  private static void floodTheMapEdges(City city) {
    for (int x = 0; x < city.getCityMap().getWidth(); x++) {
      city.getCityMap().setTile(x, 0, TileConstants.CHANNEL);
      city.getCityMap().setTile(x, city.getCityMap().getHeight() - 1, TileConstants.CHANNEL);
    }
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      city.getCityMap().setTile(0, y, TileConstants.CHANNEL);
      city.getCityMap().setTile(city.getCityMap().getWidth() - 1, y, TileConstants.CHANNEL);
    }
  }

  @Test
  void aPoweredAirportSendsOutPlanesAndCopters() {
    City city = TownFixture.flatCity(4);
    TownFixture.buildOk(city, MicropolisTool.AIRPORT, 30, 30);
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, 36, 30);

    assertThat(spritesSeen(city, 6000)).contains(SpriteKind.AIR, SpriteKind.COP);
  }

  @Test
  void aPoweredSeaportAttractsShips() {
    City city = TownFixture.flatCity(4);
    floodTheMapEdges(city);
    TownFixture.buildOk(city, MicropolisTool.SEAPORT, 30, 30);
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, 34, 30);

    assertThat(spritesSeen(city, 6000)).contains(SpriteKind.SHI);
  }

  @ParameterizedTest
  @ValueSource(chars = {TileConstants.BRWH, TileConstants.BRWV})
  void anOpenDrawbridgeClosesWithoutShipsNearby(char openBridge) {
    City city = TownFixture.flatCity(4);
    city.getCityMap().setTile(20, 20, openBridge);
    TownFixture.tick(city, 3000);

    assertThat(city.getCityMap().getTile(20, 20)).isNotEqualTo(openBridge);
  }

  @Test
  void draggingABuildingToolMovesTheBuilding() {
    ToolStroke stroke =
        MicropolisTool.POWERPLANT.beginStroke(TownFixture.flatCity(4).getToolTarget(), 10, 10);
    stroke.dragTo(40, 50);

    assertThat(stroke.getBounds()).isEqualTo(new CityRect(39, 49, 4, 4));
  }
}
