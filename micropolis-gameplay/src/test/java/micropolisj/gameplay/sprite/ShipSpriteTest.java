package micropolisj.gameplay.sprite;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.MessageRecorder;
import micropolisj.gameplay.Sprite;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/** Characterization tests for the cargo ship. */
class ShipSpriteTest {

  private static final int EAST = 3;

  private static CityParts channelCity(long seed) {
    CityParts parts = TownFixture.flatParts(seed);
    for (int y = 0; y < parts.getMap().getHeight(); y++) {
      for (int x = 0; x < parts.getMap().getWidth(); x++) {
        parts.getMap().setTile(x, y, CHANNEL);
      }
    }
    return parts;
  }

  private static void move(Sprite sprite, int times) {
    for (int i = 0; i < times; i++) {
      sprite.move();
    }
  }

  @Test
  void shipStartsAtTheCenterOfItsTile() {
    CityParts parts = channelCity(1);

    ShipSprite ship = new ShipSprite(parts, 10, 20, 0);

    assertThat(ship.getX()).isEqualTo(10 * 16 + 8);
  }

  @Test
  void shipStartsFacingTheGivenEdge() {
    CityParts parts = channelCity(2);

    ShipSprite ship = new ShipSprite(parts, 10, 20, EAST);

    assertThat(ship.getFrame()).isEqualTo(EAST);
  }

  @Test
  void shipLessThanATileLeftOfTheMapDisappears() {
    CityParts parts = channelCity(4);
    ShipSprite ship = new ShipSprite(parts, -1, 20, EAST);

    ship.move();

    assertThat(ship.getFrame()).isZero();
  }

  @Test
  void explosionLessThanATileLeftOfTheMapIsReportedOffTheMap() {
    CityParts parts = channelCity(5);
    MessageRecorder recorder = new MessageRecorder();
    parts.getCityEvents().subscribe(recorder);

    new ShipSprite(parts, -1, 20, EAST).explodeSprite();

    assertThat(recorder.getSoundLocations()).containsExactly(new CityLocation(-1, 20));
  }

  @Test
  void shipSailingOffTheMapDisappears() {
    CityParts parts = channelCity(3);
    ShipSprite ship = new ShipSprite(parts, parts.getMap().getWidth() + 5, 20, EAST);

    ship.move();

    assertThat(ship.getFrame()).isZero();
  }

  @Test
  void shipOnLandSinksAndIsRemoved() {
    CityParts parts = TownFixture.flatParts(4);
    ShipSprite ship = new ShipSprite(parts, 50, 50, 0);

    ship.move();

    assertThat(ship.getFrame()).isZero();
  }

  @Test
  void shipOnAChannelKeepsSailing() {
    CityParts parts = channelCity(5);
    ShipSprite ship = new ShipSprite(parts, 60, 50, 0);

    move(ship, 100);

    assertThat(ship.getFrame()).isNotZero();
  }

  @Test
  void shipOnAChannelEventuallyChangesPosition() {
    CityParts parts = channelCity(6);
    ShipSprite ship = new ShipSprite(parts, 60, 50, 0);
    int startX = ship.getX();
    int startY = ship.getY();

    move(ship, 200);

    assertThat(ship.getX() != startX || ship.getY() != startY).isTrue();
  }
}
