package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.engine.map.TileConstants;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolStroke;
import org.junit.jupiter.api.Test;

class ShipAndTrainTest {

  private static Micropolis cityWithChannelRow(long seed, int row) {
    Micropolis city = TestTown.flatCity(seed);
    for (int x = 0; x < city.getWidth(); x++) {
      city.setTile(x, row, TileConstants.CHANNEL);
    }
    return city;
  }

  private static Micropolis cityWithPond(long seed) {
    Micropolis city = TestTown.flatCity(seed);
    for (int y = 30; y <= 70; y++) {
      for (int x = 40; x <= 80; x++) {
        city.setTile(x, y, TileConstants.CHANNEL);
      }
    }
    return city;
  }

  @Test
  void shipOnLandWrecksItself() {
    Micropolis city = TestTown.flatCity(1);
    ShipSprite ship = new ShipSprite(city, 60, 50, 3);

    for (int i = 0; i < 40 && ship.getFrame() != 0; i++) {
      ship.move();
    }

    assertThat(ship.getFrame()).isZero();
    assertThat(city.hasSprite(SpriteKind.EXP)).isTrue();
  }

  @Test
  void shipOnLandSurvivesWhenDisastersAreOff() {
    Micropolis city = TestTown.flatCity(1);
    city.toggleDisasters();
    ShipSprite ship = new ShipSprite(city, 60, 50, 3);

    for (int i = 0; i < 40; i++) {
      ship.move();
    }

    assertThat(ship.getFrame()).isNotZero();
    assertThat(city.hasSprite(SpriteKind.EXP)).isFalse();
  }

  @Test
  void shipSailsAroundAPondWithoutCrashing() {
    Micropolis city = cityWithPond(2);
    ShipSprite ship = new ShipSprite(city, 60, 50, 3);
    int startX = ship.getX();
    int startY = ship.getY();
    boolean moved = false;

    for (int i = 0; i < 1500; i++) {
      ship.move();
      moved |= ship.getX() != startX || ship.getY() != startY;
    }

    assertThat(city.hasSprite(SpriteKind.EXP)).isFalse();
    assertThat(ship.getFrame()).isNotZero();
    assertThat(moved).isTrue();
  }

  @Test
  void shipInADeadEndChannelWrecksItself() {
    Micropolis city = cityWithChannelRow(2, 50);
    ShipSprite ship = new ShipSprite(city, 60, 50, 3);

    for (int i = 0; i < 3000 && ship.getFrame() != 0; i++) {
      ship.move();
    }

    assertThat(ship.getFrame()).isZero();
  }

  @Test
  void shipLeavesTheMapWhenItSailsOutside() {
    Micropolis city = cityWithChannelRow(3, 50);
    ShipSprite ship = new ShipSprite(city, 0, 50, 7);
    ship.setX(-100);

    for (int i = 0; i < 20 && ship.getFrame() != 0; i++) {
      ship.move();
    }

    assertThat(ship.getFrame()).isZero();
  }

  @Test
  void generateShipStartsAtChannelOnEveryEdge() {
    for (int edge = 0; edge < 4; edge++) {
      boolean created = false;
      for (long seed = 0; seed < 40 && !created; seed++) {
        Micropolis city = new Micropolis(new Random(seed));
        for (int y = 0; y < city.getHeight(); y++) {
          for (int x = 0; x < city.getWidth(); x++) {
            city.setTile(x, y, TileConstants.DIRT);
          }
        }
        for (int x = 5; x < city.getWidth() - 3; x++) {
          city.setTile(x, 0, TileConstants.CHANNEL);
          city.setTile(x, city.getHeight() - 1, TileConstants.CHANNEL);
        }
        for (int y = 2; y < city.getHeight() - 3; y++) {
          city.setTile(0, y, TileConstants.CHANNEL);
          city.setTile(city.getWidth() - 1, y, TileConstants.CHANNEL);
        }
        city.generateShip();
        created = city.hasSprite(SpriteKind.SHI);
      }
      assertThat(created).as("seed search for an edge").isTrue();
    }
  }

  @Test
  void generateShipDoesNothingWithoutChannel() {
    Micropolis city = TestTown.flatCity(4);
    for (int i = 0; i < 20; i++) {
      city.generateShip();
    }
    assertThat(city.hasSprite(SpriteKind.SHI)).isFalse();
  }

  @Test
  void trainRidesBackAndForthOnADeadEndTrack() {
    Micropolis city = TestTown.flatCity(5);
    ToolStroke rail = MicropolisTool.RAIL.beginStroke(city, 20, 30);
    rail.dragTo(40, 30);
    rail.apply();
    TrainSprite train = new TrainSprite(city, 25, 30);
    int startX = train.getX();
    boolean moved = false;

    for (int i = 0; i < 1000; i++) {
      city.animate();
      train.move();
      moved |= train.getX() != startX;
    }

    assertThat(moved).isTrue();
    assertThat(train.getFrame()).isNotZero();
    assertThat(train.getX() / 16).isBetween(20, 40);
  }

  @Test
  void trainWithoutRailsRetiresImmediately() {
    Micropolis city = TestTown.flatCity(6);
    TrainSprite train = new TrainSprite(city, 25, 30);

    for (int i = 0; i < 40; i++) {
      city.animate();
      train.move();
    }

    assertThat(train.getFrame()).isZero();
  }
}
