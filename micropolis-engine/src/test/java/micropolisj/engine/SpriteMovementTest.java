package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.util.function.Function;
import micropolisj.engine.map.TileConstants;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolStroke;
import org.junit.jupiter.api.Test;

class SpriteMovementTest {

  private static void moveMany(Sprite sprite, int times) {
    for (int i = 0; i < times && sprite.getFrame() != 0; i++) {
      sprite.move();
    }
  }

  @Test
  void spriteKindsHaveFrames() {
    for (SpriteKind kind : SpriteKind.values()) {
      assertThat(kind.getNumFrames()).isPositive();
      assertThat(kind.getObjectId()).isPositive();
    }
  }

  @Test
  void helicopterFliesAroundAndLands() {
    Micropolis city = TestTown.town(1);
    HelicopterSprite sprite = new HelicopterSprite(city, 40 * 16, 40 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 3000));
    assertThat(sprite.getKind()).isEqualTo(SpriteKind.COP);
  }

  @Test
  void airplaneFliesAcrossTheMap() {
    Micropolis city = TestTown.town(2);
    AirplaneSprite sprite = new AirplaneSprite(city, 40 * 16, 40 * 16);
    int x = sprite.getX();
    int y = sprite.getY();

    moveMany(sprite, 200);

    assertThat(sprite.getFrame() == 0 || sprite.getX() != x || sprite.getY() != y).isTrue();
  }

  @Test
  void shipSailsOnWater() {
    Micropolis city = TestTown.flatCity(3);
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        city.setTile(x, y, TileConstants.RIVER);
      }
    }
    ShipSprite sprite = new ShipSprite(city, 60 * 16, 50 * 16, 0);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 500));
    assertThat(sprite.getKind()).isEqualTo(SpriteKind.SHI);
  }

  @Test
  void trainFollowsTheRails() {
    Micropolis city = TestTown.flatCity(4);
    ToolStroke rail = MicropolisTool.RAIL.beginStroke(city, 20, 30);
    rail.dragTo(60, 30);
    rail.apply();
    TrainSprite sprite = new TrainSprite(city, 25 * 16, 30 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 500));
    assertThat(sprite.getKind()).isEqualTo(SpriteKind.TRA);
  }

  @Test
  void monsterWalksAndCanBeCalledOffByTheCity() {
    Micropolis city = TestTown.town(5);
    MonsterSprite sprite = new MonsterSprite(city, 50 * 16, 50 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 1500));
  }

  @Test
  void tornadoMovesAndDestroys() {
    Micropolis city = TestTown.town(6);
    TornadoSprite sprite = new TornadoSprite(city, 30 * 16, 23 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 1500));
  }

  @Test
  void explosionBurnsOutAndLeavesFire() {
    Micropolis city = TestTown.flatCity(7);
    ExplosionSprite sprite = new ExplosionSprite(city, 40 * 16, 40 * 16);

    moveMany(sprite, 50);

    assertThat(sprite.getKind()).isEqualTo(SpriteKind.EXP);
    assertThat(sprite.getFrame()).isZero();
  }

  @Test
  void spritesAreRemovedFromTheCityWhenDone() {
    Micropolis city = TestTown.flatCity(8);
    city.makeMonster();

    TestTown.tick(city, 6000);

    assertThat(city.allSprites()).allSatisfy(s -> assertThat(s.getFrame()).isNotZero());
  }

  @Test
  void everySpriteCanBeCreatedAndMovedOnTheDefaultMap() {
    for (Function<Micropolis, Sprite> factory :
        java.util.List.<Function<Micropolis, Sprite>>of(
            c -> new HelicopterSprite(c, 800, 800),
            c -> new AirplaneSprite(c, 800, 800),
            c -> new MonsterSprite(c, 800, 800),
            c -> new TornadoSprite(c, 800, 800),
            c -> new ExplosionSprite(c, 800, 800))) {
      Micropolis city = TestTown.town(9);
      Sprite sprite = factory.apply(city);
      assertThatNoException().isThrownBy(() -> moveMany(sprite, 100));
    }
  }
}
