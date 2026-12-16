package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import java.util.stream.LongStream;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.sprite.ShipSprite;
import org.junit.jupiter.api.Test;

/** Where ships are created and how they sail. */
class ShipVoyageTest {

  private static CityParts cityWithPond() {
    CityParts parts = TownFixture.flatParts(2);
    for (int y = 30; y <= 70; y++) {
      for (int x = 40; x <= 80; x++) {
        parts.getMap().setTile(x, y, TileConstants.CHANNEL);
      }
    }
    return parts;
  }

  /** Lets the ship sail for a while and tells whether it moved at all. */
  private static boolean sail(ShipSprite ship) {
    int startX = ship.getX();
    int startY = ship.getY();
    boolean moved = false;
    for (int i = 0; i < 1500; i++) {
      ship.move();
      moved |= ship.getX() != startX || ship.getY() != startY;
    }
    return moved;
  }

  /** Tells whether a ship appears in a city whose edges are channels. */
  private static boolean generatesShip(long seed) {
    CityParts parts = new CityParts(new Random(seed));
    int width = parts.getMap().getWidth();
    int height = parts.getMap().getHeight();
    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        parts.getMap().setTile(x, y, TileConstants.DIRT);
      }
    }
    for (int x = 5; x < width - 3; x++) {
      parts.getMap().setTile(x, 0, TileConstants.CHANNEL);
      parts.getMap().setTile(x, height - 1, TileConstants.CHANNEL);
    }
    for (int y = 2; y < height - 3; y++) {
      parts.getMap().setTile(0, y, TileConstants.CHANNEL);
      parts.getMap().setTile(width - 1, y, TileConstants.CHANNEL);
    }
    parts.getSpawner().generateShip();
    return parts.getSprites().has(SpriteKind.SHI);
  }

  @Test
  void shipSailsAroundAPond() {
    assertThat(sail(new ShipSprite(cityWithPond(), 60, 50, 3))).isTrue();
  }

  @Test
  void shipInAPondStaysAfloat() {
    ShipSprite ship = new ShipSprite(cityWithPond(), 60, 50, 3);

    sail(ship);

    assertThat(ship.getFrame()).isNotZero();
  }

  @Test
  void shipInAPondDoesNotCrash() {
    CityParts parts = cityWithPond();

    sail(new ShipSprite(parts, 60, 50, 3));

    assertThat(parts.getSprites().has(SpriteKind.EXP)).isFalse();
  }

  @Test
  void generateShipStartsAtAChannelOnTheMapEdge() {
    assertThat(LongStream.range(0, 40)).anyMatch(ShipVoyageTest::generatesShip);
  }

  @Test
  void generateShipDoesNothingWithoutChannel() {
    CityParts parts = TownFixture.flatParts(4);

    for (int i = 0; i < 20; i++) {
      parts.getSpawner().generateShip();
    }

    assertThat(parts.getSprites().has(SpriteKind.SHI)).isFalse();
  }
}
