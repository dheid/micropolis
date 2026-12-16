package micropolisj.gameplay;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import micropolisj.foundation.view.SpriteKind;
import org.junit.jupiter.api.Test;

/** The disasters that roam the map as sprites. */
class RoamingDisasterTest {

  private static CityParts townWithMonster() {
    CityParts parts = TownFixture.townParts(4);
    new City(parts).getDisasters().monster();
    return parts;
  }

  private static Sprite monsterOf(CityParts parts) {
    return checkNotNull(parts.getSprites().find(SpriteKind.GOD));
  }

  @Test
  void monsterAppears() {
    assertThat(townWithMonster().getSprites().has(SpriteKind.GOD)).isTrue();
  }

  @Test
  void monsterMovesOrLeaves() {
    CityParts parts = townWithMonster();
    Sprite monster = monsterOf(parts);
    int x = monster.getX();
    int y = monster.getY();

    TownFixture.tick(new City(parts), 400);

    assertThat(
            !parts.getSprites().has(SpriteKind.GOD) || monster.getX() != x || monster.getY() != y)
        .isTrue();
  }

  @Test
  void tornadoAppears() {
    CityParts parts = TownFixture.townParts(6);

    new City(parts).getDisasters().tornado();

    assertThat(parts.getSprites().has(SpriteKind.TOR)).isTrue();
  }

  @Test
  void tornadoEventuallyLeavesWithoutCrashing() {
    City city = TownFixture.town(6);
    city.getDisasters().tornado();

    assertThatNoException().isThrownBy(() -> TownFixture.tick(city, 6000));
  }
}
