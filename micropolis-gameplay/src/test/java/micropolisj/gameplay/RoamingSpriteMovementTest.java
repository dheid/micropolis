package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.util.function.Function;
import java.util.stream.Stream;
import micropolisj.gameplay.sprite.AirplaneSprite;
import micropolisj.gameplay.sprite.ExplosionSprite;
import micropolisj.gameplay.sprite.HelicopterSprite;
import micropolisj.gameplay.sprite.MonsterSprite;
import micropolisj.gameplay.sprite.TornadoSprite;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** Movement of disasters and explosions, and of every kind of sprite on the default map. */
class RoamingSpriteMovementTest {

  private static void moveMany(Sprite sprite, int times) {
    for (int i = 0; i < times && sprite.getFrame() != 0; i++) {
      sprite.move();
    }
  }

  private static Named<Function<CityParts, Sprite>> factory(
      String name, Function<CityParts, Sprite> factory) {
    return Named.of(name, factory);
  }

  private static Stream<Named<Function<CityParts, Sprite>>> factories() {
    return Stream.of(
        factory("helicopter", c -> new HelicopterSprite(c, 800, 800)),
        factory("airplane", c -> new AirplaneSprite(c, 800, 800)),
        factory("monster", c -> new MonsterSprite(c, 800, 800)),
        factory("tornado", c -> new TornadoSprite(c, 800, 800)),
        factory("explosion", c -> new ExplosionSprite(c, 800, 800)));
  }

  @Test
  void monsterWalksWithoutFailing() {
    MonsterSprite sprite = new MonsterSprite(TownFixture.townParts(5), 50 * 16, 50 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 1500));
  }

  @Test
  void tornadoMovesAndDestroys() {
    TornadoSprite sprite = new TornadoSprite(TownFixture.townParts(6), 30 * 16, 23 * 16);

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 1500));
  }

  @Test
  void explosionBurnsOut() {
    ExplosionSprite sprite = new ExplosionSprite(TownFixture.flatParts(7), 40 * 16, 40 * 16);

    moveMany(sprite, 50);

    assertThat(sprite.getFrame()).isZero();
  }

  @Test
  void spritesAreRemovedFromTheCityWhenDone() {
    City city = TownFixture.flatCity(8);
    city.getDisasters().monster();

    TownFixture.tick(city, 6000);

    assertThat(city.getMapSource().sprites().get())
        .allSatisfy(s -> assertThat(s.getFrame()).isNotZero());
  }

  @ParameterizedTest
  @MethodSource("factories")
  void everySpriteCanBeCreatedAndMovedOnTheDefaultMap(Function<CityParts, Sprite> factory) {
    Sprite sprite = factory.apply(TownFixture.townParts(9));

    assertThatNoException().isThrownBy(() -> moveMany(sprite, 100));
  }
}
