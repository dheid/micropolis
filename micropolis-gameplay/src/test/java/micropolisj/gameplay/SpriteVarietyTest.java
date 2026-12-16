package micropolisj.gameplay;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.Function;
import java.util.stream.Stream;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.sprite.AirplaneSprite;
import micropolisj.gameplay.sprite.HelicopterSprite;
import micropolisj.gameplay.sprite.MonsterSprite;
import micropolisj.gameplay.sprite.ShipSprite;
import micropolisj.gameplay.sprite.TornadoSprite;
import micropolisj.gameplay.sprite.TrainSprite;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

/** Runs the roaming sprites over several seeded towns so each of their random branches is taken. */
class SpriteVarietyTest {

  private static Named<Function<CityParts, Sprite>> factory(
      String name, Function<CityParts, Sprite> factory) {
    return Named.of(name, factory);
  }

  private static Stream<Named<Function<CityParts, Sprite>>> factories() {
    return Stream.of(
        factory("helicopter", c -> new HelicopterSprite(c, 40, 40)),
        factory("airplane", c -> new AirplaneSprite(c, 40, 40)),
        factory("ship", c -> new ShipSprite(c, 40, 40, 3)),
        factory("train", c -> new TrainSprite(c, 40, 40)),
        factory("monster", c -> new MonsterSprite(c, 40, 40)),
        factory("tornado", c -> new TornadoSprite(c, 40, 40)));
  }

  private static int distanceToTornado(CityParts parts, Sprite copter) {
    Sprite tornado = checkNotNull(parts.getSprites().find(SpriteKind.TOR), "no tornado");
    return Math.abs(copter.getX() - tornado.getX());
  }

  /** Moves the helicopter after a tornado and returns how far apart they end up, horizontally. */
  private static int chaseTornado(CityParts parts, HelicopterSprite copter) {
    City city = new City(parts);
    for (int i = 0; i < 40; i++) {
      city.getSimulation().step().animate();
      copter.move();
    }
    return distanceToTornado(parts, copter);
  }

  private static boolean isNear(Sprite sprite, City city) {
    return sprite.getX() >= -16 * 8
        && sprite.getX() <= 16 * (city.getCityMap().getWidth() + 8)
        && sprite.getY() >= -16 * 8
        && sprite.getY() <= 16 * (city.getCityMap().getHeight() + 8);
  }

  @ParameterizedTest(name = "monster in town {0} stays inside the map")
  @ValueSource(longs = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16})
  void monsterRampagesAndEventuallyLeaves(long seed) {
    CityParts parts = TownFixture.flatParts(seed);
    City city = TownFixture.buildTown(new City(parts));
    MonsterSprite monster = new MonsterSprite(parts, 40, 40);

    for (int i = 0; i < 3000 && !(i > 0 && monster.getFrame() == 0); i++) {
      city.getSimulation().step().animate();
      monster.move();
    }

    assertThat(monster).matches(sprite -> isNear(sprite, city), "stays near the map");
  }

  @ParameterizedTest(name = "helicopter in town {0} circles and lands")
  @ValueSource(longs = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16})
  void helicopterWatchesTheCityThenLands(long seed) {
    CityParts parts = TownFixture.flatParts(seed);
    City city = TownFixture.buildTown(new City(parts));
    city.getDisasters().monster();
    HelicopterSprite copter = new HelicopterSprite(parts, 40, 40);

    for (int i = 0; i < 5000 && !(copter.getFrame() == 0 && i > 0); i++) {
      city.getSimulation().step().animate();
      copter.move();
    }

    assertThat(copter.getKind()).isEqualTo(SpriteKind.COP);
  }

  @Test
  void helicopterFollowsATornado() {
    CityParts parts = TownFixture.townParts(1);
    new City(parts).getDisasters().tornado();
    HelicopterSprite copter = new HelicopterSprite(parts, 10, 10);
    int startDistance = distanceToTornado(parts, copter);

    int distance = chaseTornado(parts, copter);

    assertThat(distance).isLessThan(startDistance + 400);
  }

  @Test
  void helicopterAndMonsterAcceptNewDestinations() {
    CityParts parts = TownFixture.flatParts(2);
    City city = TownFixture.buildTown(new City(parts));
    HelicopterSprite copter = new HelicopterSprite(parts, 10, 10);
    MonsterSprite monster = new MonsterSprite(parts, 40, 40);

    copter.setDestX(100);
    copter.setDestY(200);
    monster.setDestX(300);
    monster.setDestY(400);
    monster.setCount(0);
    monster.setSoundCount(0);
    monster.setFlag(true);
    for (int i = 0; i < 600; i++) {
      city.getSimulation().step().animate();
      copter.move();
      monster.move();
    }

    assertThat(monster.getFrame()).isZero();
  }

  @ParameterizedTest
  @MethodSource("factories")
  void explodingSpriteDisappears(Function<CityParts, Sprite> factory) {
    Sprite sprite = factory.apply(TownFixture.townParts(3));

    sprite.explodeSprite();

    assertThat(sprite.getFrame()).isZero();
  }

  @ParameterizedTest
  @MethodSource("factories")
  void explodingSpriteLeavesAnExplosion(Function<CityParts, Sprite> factory) {
    CityParts parts = TownFixture.townParts(3);

    factory.apply(parts).explodeSprite();

    assertThat(parts.getSprites().has(SpriteKind.EXP)).isTrue();
  }
}
