package micropolisj.engine;

import static micropolisj.engine.TileConstants.CHANNEL;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** Characterization tests for the cargo ship. */
class ShipSpriteTest {

  private static final int EAST = 3;

  private static Micropolis channelCity(long seed) {
    Micropolis city = TestTown.flatCity(seed);
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        city.setTile(x, y, (char) CHANNEL);
      }
    }
    return city;
  }

  private static void move(Sprite sprite, int times) {
    for (int i = 0; i < times; i++) {
      sprite.move();
    }
  }

  @Test
  void shipStartsAtTheCenterOfItsTile() {
    Micropolis city = channelCity(1);

    ShipSprite ship = new ShipSprite(city, 10, 20, 0);

    assertThat(ship.getX()).isEqualTo(10 * 16 + 8);
  }

  @Test
  void shipStartsFacingTheGivenEdge() {
    Micropolis city = channelCity(2);

    ShipSprite ship = new ShipSprite(city, 10, 20, EAST);

    assertThat(ship.getFrame()).isEqualTo(EAST);
  }

  @Test
  void shipSailingOffTheMapDisappears() {
    Micropolis city = channelCity(3);
    ShipSprite ship = new ShipSprite(city, city.getWidth() + 5, 20, EAST);

    ship.move();

    assertThat(ship.getFrame()).isZero();
  }

  @Test
  void shipOnLandSinksAndIsRemoved() {
    Micropolis city = TestTown.flatCity(4);
    ShipSprite ship = new ShipSprite(city, 50, 50, 0);

    ship.move();

    assertThat(ship.getFrame()).isZero();
  }

  @Test
  void shipOnAChannelKeepsSailing() {
    Micropolis city = channelCity(5);
    ShipSprite ship = new ShipSprite(city, 60, 50, 0);

    move(ship, 100);

    assertThat(ship.getFrame()).isNotZero();
  }

  @Test
  void shipOnAChannelEventuallyChangesPosition() {
    Micropolis city = channelCity(6);
    ShipSprite ship = new ShipSprite(city, 60, 50, 0);
    int startX = ship.getX();
    int startY = ship.getY();

    move(ship, 200);

    assertThat(ship.getX() != startX || ship.getY() != startY).isTrue();
  }
}
