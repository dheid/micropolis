package micropolisj.engine;

import static micropolisj.engine.TileConstants.CHANNEL;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Creation rules for sprites that the engine spawns on its own. */
class MicropolisSpriteGenerationTest {

  private static Micropolis cityWithChannelOnAllEdges(long seed) {
    Micropolis city = TestTown.flatCity(seed);
    for (int x = 0; x < city.getWidth(); x++) {
      city.setTile(x, 0, (char) CHANNEL);
      city.setTile(x, city.getHeight() - 1, (char) CHANNEL);
    }
    for (int y = 0; y < city.getHeight(); y++) {
      city.setTile(0, y, (char) CHANNEL);
      city.setTile(city.getWidth() - 1, y, (char) CHANNEL);
    }
    return city;
  }

  @Test
  void shipAppearsWhereAChannelReachesTheMapEdge() {
    Micropolis city = cityWithChannelOnAllEdges(1);

    city.generateShip();

    assertThat(city.hasSprite(SpriteKind.SHI)).isTrue();
  }

  @Test
  void noShipAppearsWithoutAChannel() {
    Micropolis city = TestTown.flatCity(2);

    city.generateShip();

    assertThat(city.hasSprite(SpriteKind.SHI)).isFalse();
  }

  @Test
  void onlyOneHelicopterExistsAtATime() {
    Micropolis city = TestTown.flatCity(3);

    city.generateCopter(10, 10);
    city.generateCopter(20, 20);

    assertThat(city.getSprites()).hasSize(1);
  }

  @Test
  void onlyOneAirplaneExistsAtATime() {
    Micropolis city = TestTown.flatCity(4);

    city.generatePlane(10, 10);
    city.generatePlane(20, 20);

    assertThat(city.getSprites()).hasSize(1);
  }

  @Test
  void noTrainAppearsInATownWithoutPopulation() {
    Micropolis city = TestTown.flatCity(5);

    for (int i = 0; i < 500; i++) {
      city.generateTrain(10, 10);
    }

    assertThat(city.hasSprite(SpriteKind.TRA)).isFalse();
  }
}
