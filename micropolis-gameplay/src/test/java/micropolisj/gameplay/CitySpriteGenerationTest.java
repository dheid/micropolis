package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.SpriteKind;
import org.junit.jupiter.api.Test;

/** Creation rules for sprites that the engine spawns on its own. */
class CitySpriteGenerationTest {

  private static CityParts cityWithChannelOnAllEdges(long seed) {
    CityParts parts = TownFixture.flatParts(seed);
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      parts.getMap().setTile(x, 0, CHANNEL);
      parts.getMap().setTile(x, parts.getMap().getHeight() - 1, CHANNEL);
    }
    for (int y = 0; y < parts.getMap().getHeight(); y++) {
      parts.getMap().setTile(0, y, CHANNEL);
      parts.getMap().setTile(parts.getMap().getWidth() - 1, y, CHANNEL);
    }
    return parts;
  }

  @Test
  void shipAppearsWhereAChannelReachesTheMapEdge() {
    CityParts parts = cityWithChannelOnAllEdges(1);

    parts.getSpawner().generateShip();

    assertThat(parts.getSprites().has(SpriteKind.SHI)).isTrue();
  }

  @Test
  void noShipAppearsWithoutAChannel() {
    CityParts parts = TownFixture.flatParts(2);

    parts.getSpawner().generateShip();

    assertThat(parts.getSprites().has(SpriteKind.SHI)).isFalse();
  }

  @Test
  void onlyOneHelicopterExistsAtATime() {
    CityParts parts = TownFixture.flatParts(3);

    parts.getSpawner().generateCopter(10, 10);
    parts.getSpawner().generateCopter(20, 20);

    assertThat(parts.getSprites().view()).hasSize(1);
  }

  @Test
  void onlyOneAirplaneExistsAtATime() {
    CityParts parts = TownFixture.flatParts(4);

    parts.getSpawner().generatePlane(10, 10);
    parts.getSpawner().generatePlane(20, 20);

    assertThat(parts.getSprites().view()).hasSize(1);
  }

  @Test
  void noTrainAppearsInATownWithoutPopulation() {
    CityParts parts = TownFixture.flatParts(5);

    for (int i = 0; i < 500; i++) {
      parts.getSpawner().generateTrain(10, 10);
    }

    assertThat(parts.getSprites().has(SpriteKind.TRA)).isFalse();
  }
}
