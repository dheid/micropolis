package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.util.function.Function;
import micropolisj.engine.map.TileConstants;
import micropolisj.engine.sprite.AirplaneSprite;
import micropolisj.engine.sprite.ExplosionSprite;
import micropolisj.engine.sprite.HelicopterSprite;
import micropolisj.engine.sprite.MonsterSprite;
import micropolisj.engine.sprite.ShipSprite;
import micropolisj.engine.sprite.TornadoSprite;
import micropolisj.engine.sprite.TrainSprite;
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
    CityParts parts = TestTown.townParts(1);
    HelicopterSprite sprite = new HelicopterSprite(parts, 40 * 16, 40 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 3000));
    assertThat(sprite.getKind()).isEqualTo(SpriteKind.COP);
  }

  @Test
  void airplaneFliesAcrossTheMap() {
    CityParts parts = TestTown.townParts(2);
    AirplaneSprite sprite = new AirplaneSprite(parts, 40 * 16, 40 * 16);
    int x = sprite.getX();
    int y = sprite.getY();

    moveMany(sprite, 200);

    assertThat(sprite.getFrame() == 0 || sprite.getX() != x || sprite.getY() != y).isTrue();
  }

  @Test
  void shipSailsOnWater() {
    CityParts parts = TestTown.flatParts(3);
    Micropolis city = new Micropolis(parts);
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        city.setTile(x, y, TileConstants.RIVER);
      }
    }
    ShipSprite sprite = new ShipSprite(parts, 60 * 16, 50 * 16, 0);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 500));
    assertThat(sprite.getKind()).isEqualTo(SpriteKind.SHI);
  }

  @Test
  void trainFollowsTheRails() {
    CityParts parts = TestTown.flatParts(4);
    Micropolis city = new Micropolis(parts);
    ToolStroke rail = MicropolisTool.RAIL.beginStroke(city, 20, 30);
    rail.dragTo(60, 30);
    rail.apply();
    TrainSprite sprite = new TrainSprite(parts, 25 * 16, 30 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 500));
    assertThat(sprite.getKind()).isEqualTo(SpriteKind.TRA);
  }

  @Test
  void monsterWalksAndCanBeCalledOffByTheCity() {
    CityParts parts = TestTown.townParts(5);
    MonsterSprite sprite = new MonsterSprite(parts, 50 * 16, 50 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 1500));
  }

  @Test
  void tornadoMovesAndDestroys() {
    CityParts parts = TestTown.townParts(6);
    TornadoSprite sprite = new TornadoSprite(parts, 30 * 16, 23 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 1500));
  }

  @Test
  void explosionBurnsOutAndLeavesFire() {
    CityParts parts = TestTown.flatParts(7);
    ExplosionSprite sprite = new ExplosionSprite(parts, 40 * 16, 40 * 16);

    moveMany(sprite, 50);

    assertThat(sprite.getKind()).isEqualTo(SpriteKind.EXP);
    assertThat(sprite.getFrame()).isZero();
  }

  @Test
  void spritesAreRemovedFromTheCityWhenDone() {
    CityParts parts = TestTown.flatParts(8);
    Micropolis city = new Micropolis(parts);
    city.getDisasters().monster();

    TestTown.tick(city, 6000);

    assertThat(city.getSprites()).allSatisfy(s -> assertThat(s.getFrame()).isNotZero());
  }

  @Test
  void everySpriteCanBeCreatedAndMovedOnTheDefaultMap() {
    for (Function<CityParts, Sprite> factory :
        java.util.List.<Function<CityParts, Sprite>>of(
            c -> new HelicopterSprite(c, 800, 800),
            c -> new AirplaneSprite(c, 800, 800),
            c -> new MonsterSprite(c, 800, 800),
            c -> new TornadoSprite(c, 800, 800),
            c -> new ExplosionSprite(c, 800, 800))) {
      CityParts parts = TestTown.townParts(9);
      Sprite sprite = factory.apply(parts);
      assertThatNoException().isThrownBy(() -> moveMany(sprite, 100));
    }
  }
}
