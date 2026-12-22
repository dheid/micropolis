package micropolisj.gameplay.sprite;

import static com.google.common.base.Preconditions.checkNotNull;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class CarefulPilotsTest {

  private static CityParts carefulCity() {
    CityParts parts = TownFixture.flatParts(1);
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.CAREFUL_PILOTS, /* on= */ true);
    return parts;
  }

  private static Sprite added(CityParts parts, Sprite sprite) {
    parts.getSprites().add(sprite);
    return sprite;
  }

  private static Sprite monsterIn(CityParts parts) {
    new City(parts).getDisasters().monster();
    return checkNotNull(parts.getSprites().find(SpriteKind.GOD));
  }

  @Test
  void airplanesPassEachOther() {
    CityParts parts = carefulCity();
    Sprite first = added(parts, new AirplaneSprite(parts, 50, 50));
    Sprite second = added(parts, new AirplaneSprite(parts, 50, 50));

    first.move();

    assertThat(new boolean[] {first.isVisible(), second.isVisible()}).containsExactly(true, true);
  }

  @Test
  void anAirplaneAndAHelicopterPassEachOther() {
    CityParts parts = carefulCity();
    Sprite plane = added(parts, new AirplaneSprite(parts, 50, 50));
    Sprite copter = added(parts, new HelicopterSprite(parts, 50, 50));

    plane.move();

    assertThat(new boolean[] {plane.isVisible(), copter.isVisible()}).containsExactly(true, true);
  }

  @Test
  void aMonsterStillBlowsUpAShip() {
    CityParts parts = carefulCity();
    Sprite monster = monsterIn(parts);
    Sprite ship = added(parts, new ShipSprite(parts, monster.getX() / 16, monster.getY() / 16, 3));

    monster.move();

    assertThat(ship.isVisible()).isFalse();
  }

  @Test
  void aMonsterStillBlowsUpAnAirplane() {
    CityParts parts = carefulCity();
    Sprite monster = monsterIn(parts);
    Sprite plane =
        added(parts, new AirplaneSprite(parts, monster.getX() / 16, monster.getY() / 16));

    monster.move();

    assertThat(plane.isVisible()).isFalse();
  }

  @Test
  void theAirCrashOfTheMenuStillWorks() {
    CityParts parts = carefulCity();
    City city = new City(parts);
    Sprite plane = added(parts, new AirplaneSprite(parts, 50, 50));

    city.getDisasters().airCrash();

    assertThat(plane.isVisible()).isFalse();
  }
}
