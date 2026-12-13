package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.engine.map.TileConstants;
import micropolisj.engine.sprite.ShipSprite;
import micropolisj.engine.sprite.TrainSprite;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolStroke;
import org.junit.jupiter.api.Test;

class ShipAndTrainTest {

  private static CityParts cityWithChannelRow(long seed, int row) {
    CityParts parts = TestTown.flatParts(seed);
    for (int x = 0; x < parts.getMap().getWidth(); x++) {
      parts.getMap().setTile(x, row, TileConstants.CHANNEL);
    }
    return parts;
  }

  private static CityParts cityWithPond(long seed) {
    CityParts parts = TestTown.flatParts(seed);
    for (int y = 30; y <= 70; y++) {
      for (int x = 40; x <= 80; x++) {
        parts.getMap().setTile(x, y, TileConstants.CHANNEL);
      }
    }
    return parts;
  }

  @Test
  void shipOnLandWrecksItself() {
    CityParts parts = TestTown.flatParts(1);
    ShipSprite ship = new ShipSprite(parts, 60, 50, 3);

    for (int i = 0; i < 40 && ship.getFrame() != 0; i++) {
      ship.move();
    }

    assertThat(ship.getFrame()).isZero();
    assertThat(parts.getSprites().has(SpriteKind.EXP)).isTrue();
  }

  @Test
  void shipOnLandSurvivesWhenDisastersAreOff() {
    CityParts parts = TestTown.flatParts(1);
    parts.getSettings().toggleDisasters();
    ShipSprite ship = new ShipSprite(parts, 60, 50, 3);

    for (int i = 0; i < 40; i++) {
      ship.move();
    }

    assertThat(ship.getFrame()).isNotZero();
    assertThat(parts.getSprites().has(SpriteKind.EXP)).isFalse();
  }

  @Test
  void shipSailsAroundAPondWithoutCrashing() {
    CityParts parts = cityWithPond(2);
    ShipSprite ship = new ShipSprite(parts, 60, 50, 3);
    int startX = ship.getX();
    int startY = ship.getY();
    boolean moved = false;

    for (int i = 0; i < 1500; i++) {
      ship.move();
      moved |= ship.getX() != startX || ship.getY() != startY;
    }

    assertThat(parts.getSprites().has(SpriteKind.EXP)).isFalse();
    assertThat(ship.getFrame()).isNotZero();
    assertThat(moved).isTrue();
  }

  @Test
  void shipInADeadEndChannelWrecksItself() {
    CityParts parts = cityWithChannelRow(2, 50);
    ShipSprite ship = new ShipSprite(parts, 60, 50, 3);

    for (int i = 0; i < 3000 && ship.getFrame() != 0; i++) {
      ship.move();
    }

    assertThat(ship.getFrame()).isZero();
  }

  @Test
  void shipLeavesTheMapWhenItSailsOutside() {
    CityParts parts = cityWithChannelRow(3, 50);
    ShipSprite ship = new ShipSprite(parts, 0, 50, 7);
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
        CityParts parts = new CityParts(new Random(seed));
        for (int y = 0; y < parts.getMap().getHeight(); y++) {
          for (int x = 0; x < parts.getMap().getWidth(); x++) {
            parts.getMap().setTile(x, y, TileConstants.DIRT);
          }
        }
        for (int x = 5; x < parts.getMap().getWidth() - 3; x++) {
          parts.getMap().setTile(x, 0, TileConstants.CHANNEL);
          parts.getMap().setTile(x, parts.getMap().getHeight() - 1, TileConstants.CHANNEL);
        }
        for (int y = 2; y < parts.getMap().getHeight() - 3; y++) {
          parts.getMap().setTile(0, y, TileConstants.CHANNEL);
          parts.getMap().setTile(parts.getMap().getWidth() - 1, y, TileConstants.CHANNEL);
        }
        parts.getSpawner().generateShip();
        created = parts.getSprites().has(SpriteKind.SHI);
      }
      assertThat(created).as("seed search for an edge").isTrue();
    }
  }

  @Test
  void generateShipDoesNothingWithoutChannel() {
    CityParts parts = TestTown.flatParts(4);
    for (int i = 0; i < 20; i++) {
      parts.getSpawner().generateShip();
    }
    assertThat(parts.getSprites().has(SpriteKind.SHI)).isFalse();
  }

  @Test
  void trainRidesBackAndForthOnADeadEndTrack() {
    CityParts parts = TestTown.flatParts(5);
    Micropolis city = new Micropolis(parts);
    ToolStroke rail = MicropolisTool.RAIL.beginStroke(city, 20, 30);
    rail.dragTo(40, 30);
    rail.apply();
    TrainSprite train = new TrainSprite(parts, 25, 30);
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
    CityParts parts = TestTown.flatParts(6);
    Micropolis city = new Micropolis(parts);
    TrainSprite train = new TrainSprite(parts, 25, 30);

    for (int i = 0; i < 40; i++) {
      city.animate();
      train.move();
    }

    assertThat(train.getFrame()).isZero();
  }
}
