package micropolisj.engine;

import static micropolisj.engine.map.TileConstants.CHANNEL;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SpriteSpawnerTest {

  private final Micropolis city = TestTown.flatCity(1);
  private final Sprites sprites = new Sprites();
  private final SpriteSpawner spawner = new SpriteSpawner(city, sprites);

  @Test
  void explodesInTheMiddleOfATile() {
    spawner.explode(3, 4);

    assertThat(sprites.toArray())
        .singleElement()
        .extracting(Sprite::getX, Sprite::getY)
        .containsExactly(56, 72);
  }

  @Test
  void launchesAShipFromAChannelAtTheMapEdge() {
    for (int x = 0; x < city.getWidth(); x++) {
      city.setTile(x, 0, CHANNEL);
      city.setTile(x, city.getHeight() - 1, CHANNEL);
    }
    for (int y = 0; y < city.getHeight(); y++) {
      city.setTile(0, y, CHANNEL);
      city.setTile(city.getWidth() - 1, y, CHANNEL);
    }

    spawner.generateShip();

    assertThat(sprites.has(SpriteKind.SHI)).isTrue();
  }

  @Test
  void keepsOnlyOneHelicopter() {
    spawner.generateCopter(10, 10);
    spawner.generateCopter(20, 20);

    assertThat(sprites.toArray()).hasSize(1);
  }

  @Test
  void keepsOnlyOnePlane() {
    spawner.generatePlane(10, 10);
    spawner.generatePlane(20, 20);

    assertThat(sprites.toArray()).hasSize(1);
  }

  @Test
  void runsNoTrainInAVillage() {
    for (int i = 0; i < 200; i++) {
      spawner.generateTrain(10, 10);
    }

    assertThat(sprites.has(SpriteKind.TRA)).isFalse();
  }
}
