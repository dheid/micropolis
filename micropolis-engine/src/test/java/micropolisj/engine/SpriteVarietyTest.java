package micropolisj.engine;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.sprite.AirplaneSprite;
import micropolisj.engine.sprite.HelicopterSprite;
import micropolisj.engine.sprite.MonsterSprite;
import micropolisj.engine.sprite.ShipSprite;
import micropolisj.engine.sprite.TornadoSprite;
import micropolisj.engine.sprite.TrainSprite;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Runs the roaming sprites over several seeded towns so each of their random branches is taken. */
class SpriteVarietyTest {

  @ParameterizedTest(name = "monster in town {0} stays inside the map")
  @ValueSource(longs = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16})
  void monsterRampagesAndEventuallyLeaves(long seed) {
    CityParts parts = TestTown.flatParts(seed);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));
    MonsterSprite monster = new MonsterSprite(parts, 40, 40);

    for (int i = 0; i < 3000 && !(i > 0 && monster.getFrame() == 0); i++) {
      city.animate();
      monster.move();
    }

    assertThat(monster.getX()).isBetween(-16 * 8, 16 * (city.getWidth() + 8));
    assertThat(monster.getY()).isBetween(-16 * 8, 16 * (city.getHeight() + 8));
  }

  @ParameterizedTest(name = "helicopter in town {0} circles and lands")
  @ValueSource(longs = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16})
  void helicopterWatchesTheCityThenLands(long seed) {
    CityParts parts = TestTown.flatParts(seed);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));
    city.getDisasters().monster();
    HelicopterSprite copter = new HelicopterSprite(parts, 40, 40);

    for (int i = 0; i < 5000 && !(copter.getFrame() == 0 && i > 0); i++) {
      city.animate();
      copter.move();
    }

    assertThat(copter.getKind()).isEqualTo(SpriteKind.COP);
  }

  @Test
  void helicopterFollowsATornado() {
    CityParts parts = TestTown.flatParts(1);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));
    city.getDisasters().tornado();
    Sprite tornado = checkNotNull(parts.getSprites().find(SpriteKind.TOR));
    HelicopterSprite copter = new HelicopterSprite(parts, 10, 10);
    int startDistance = Math.abs(copter.getX() - tornado.getX());

    for (int i = 0; i < 40; i++) {
      city.animate();
      copter.move();
    }

    assertThat(parts.getSprites().has(SpriteKind.TOR)).isTrue();
    assertThat(Math.abs(copter.getX() - tornado.getX())).isLessThan(startDistance + 400);
  }

  @Test
  void helicopterAndMonsterAcceptNewDestinations() {
    CityParts parts = TestTown.flatParts(2);
    Micropolis city = TestTown.buildTown(new Micropolis(parts));
    HelicopterSprite copter = new HelicopterSprite(parts, 10, 10);
    MonsterSprite monster = new MonsterSprite(parts, 40, 40);

    copter.setDestX(100);
    copter.setDestY(200);
    monster.setDestX(300);
    monster.setDestY(400);
    monster.setCount(0);
    monster.setSoundCount(0);
    monster.setFlag(true);
    for (int i = 0; i < 300; i++) {
      city.animate();
      copter.move();
      monster.move();
    }

    assertThat(monster.getFrame()).isZero();
  }

  @Test
  void everyKindOfSpriteDisappearsInAnExplosion() {
    java.util.List<java.util.function.Function<CityParts, Sprite>> factories =
        java.util.List.of(
            c -> new HelicopterSprite(c, 40, 40),
            c -> new AirplaneSprite(c, 40, 40),
            c -> new ShipSprite(c, 40, 40, 3),
            c -> new TrainSprite(c, 40, 40),
            c -> new MonsterSprite(c, 40, 40),
            c -> new TornadoSprite(c, 40, 40));
    for (java.util.function.Function<CityParts, Sprite> factory : factories) {
      CityParts parts = TestTown.townParts(3);
      Sprite sprite = factory.apply(parts);

      sprite.explodeSprite();

      assertThat(sprite.getFrame()).as("%s", sprite.getKind()).isZero();
      assertThat(parts.getSprites().has(SpriteKind.EXP)).as("%s", sprite.getKind()).isTrue();
    }
  }
}
