package micropolisj.gameplay.sprite;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class SpriteSpawnerTest {

  private final CityParts parts = TownFixture.flatParts(1);
  private final Sprites sprites = parts.getSprites();
  private final SpriteSpawner spawner = new SpriteSpawner(parts);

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
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      parts.getMap().setTile(x, 0, CHANNEL);
      parts.getMap().setTile(x, parts.getMap().getHeight() - 1, CHANNEL);
    }
    for (int y = 0; y < parts.getMap().getHeight(); y++) {
      parts.getMap().setTile(0, y, CHANNEL);
      parts.getMap().setTile(parts.getMap().getWidth() - 1, y, CHANNEL);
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
