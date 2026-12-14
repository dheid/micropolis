package micropolisj.engine.sprite;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.engine.CityParts;
import micropolisj.engine.Micropolis;
import micropolisj.engine.Sprite;
import micropolisj.engine.TestTown;
import micropolisj.engine.map.TileConstants;
import org.junit.jupiter.api.Test;

class MonsterSpriteTest {
  private final CityParts parts = TestTown.flatParts(1);
  private final Micropolis city = new Micropolis(parts);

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
