package micropolisj.gameplay.sprite;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

class MonsterSpriteTest {
  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  @Test
  void appearsAsFarEastOfItsSpotAsInTheOriginal() {
    MonsterSprite monster = new MonsterSprite(parts, 50, 50);

    assertThat(monster)
        .extracting(Sprite::getX, Sprite::getY)
        .containsExactly(50 * 16 + 96, 50 * 16 + 24);
  }

  @Test
  void wadesThroughRivers() {
    city.getCityMap().setTile(55, 51, TileConstants.RIVER);
    MonsterSprite monster = new MonsterSprite(parts, 50, 50);

    monster.move();

    assertThat(monster.getFrame()).isNotZero();
  }

  @Test
  void leavesTheCityWithItsHotSpot() {
    MonsterSprite monster = new MonsterSprite(parts, city.getCityMap().getWidth() - 5, 50);

    monster.move();

    assertThat(monster.getFrame()).isZero();
  }

  @Test
  void trampelsTheTileUnderItsFeet() {
    city.getCityMap().setTile(56, 51, TileConstants.WOODS);
    MonsterSprite monster = new MonsterSprite(parts, 50, 50);

    monster.move();

    assertThat(city.getCityMap().getTile(56, 51)).isEqualTo(TileConstants.TINYEXP);
  }
}
