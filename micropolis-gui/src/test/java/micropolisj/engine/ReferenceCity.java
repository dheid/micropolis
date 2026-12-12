package micropolisj.engine;

import java.util.Random;
import micropolisj.engine.map.TileConstants;
import micropolisj.engine.tool.MicropolisTool;

/**
 * A small hand-built city in the top left corner of the map, showing what the game draws. Lives in
 * the engine package to place sprites and traffic through the engine's own methods.
 */
public final class ReferenceCity {
  /** Size of the built-up area in tiles. */
  public static final int WIDTH = 24;

  public static final int HEIGHT = 16;

  private ReferenceCity() {}

  /** Land, water, roads, rails, power lines and zones; one zone is unpowered. */
  public static Micropolis build() {
    Micropolis city = flatCity();
    for (int x = 0; x < WIDTH; x++) {
      city.setTile(x, 0, TileConstants.RIVER);
      city.setTile(x, 1, TileConstants.REDGE);
      city.setTile(x, 2, TileConstants.WOODS);
      city.setTile(x, 7, TileConstants.ROADS);
      city.setTile(x, 8, TileConstants.LHRAIL);
      city.setTile(x, 9, TileConstants.LHPOWER);
    }
    // inhabited zones, which give the city a center and therefore land value
    building(city, TileConstants.RZB, 2, 5);
    building(city, TileConstants.CZB, 6, 5);
    zone(city, MicropolisTool.INDUSTRIAL, 10, 5, true);
    zone(city, MicropolisTool.RESIDENTIAL, 14, 5, false);
    zone(city, MicropolisTool.FIRE, 18, 5, true);
    zone(city, MicropolisTool.POLICE, 22, 5, true);
    zone(city, MicropolisTool.POWERPLANT, 2, 12, true);
    zone(city, MicropolisTool.NUCLEAR, 7, 12, true);
    zone(city, MicropolisTool.STADIUM, 12, 12, true);
    zone(city, MicropolisTool.SEAPORT, 17, 12, true);
    city.setTile(21, 11, TileConstants.FIRE);
    city.setTile(22, 11, TileConstants.RUBBLE);
    city.setTile(23, 11, TileConstants.FLOOD);
    city.setTile(21, 13, TileConstants.FOUNTAIN);
    city.setTile(22, 13, TileConstants.RADTILE);
    return city;
  }

  /** Puts a powered 3x3 zone whose center tile is given. */
  private static void building(Micropolis city, char center, int x, int y) {
    for (int dy = -1; dy <= 1; dy++) {
      for (int dx = -1; dx <= 1; dx++) {
        city.setTile(x + dx, y + dy, (char) (center + dy * 3 + dx));
      }
    }
    city.setTilePower(x, y, true);
  }

  /** Adds visible trains, ships, planes, monsters, tornadoes and explosions. */
  public static void addSprites(Micropolis city) {
    Sprite[] sprites = {
      new TrainSprite(city, 2, 8),
      new ShipSprite(city, 5, 1, 1),
      new AirplaneSprite(city, 9, 3),
      new HelicopterSprite(city, 13, 3),
      new MonsterSprite(city, 4, 11),
      new TornadoSprite(city, 10, 12),
      new ExplosionSprite(city, 15 * 16, 11 * 16)
    };
    for (Sprite sprite : sprites) {
      if (sprite.getFrame() == 0) {
        sprite.setFrame(1);
      }
      city.addSprite(sprite);
    }
  }

  /** Puts a different value into every overlay, rising from left to right. */
  public static void addOverlayData(Micropolis city) {
    fill(city.getPollutionMem(), WIDTH / 2, HEIGHT / 2, 20, 0);
    fill(city.getCrimeMem(), WIDTH / 2, HEIGHT / 2, 20, 0);
    fill(city.getPopDensity(), WIDTH / 2, HEIGHT / 2, 20, 0);
    fill(city.getRateOGMem(), WIDTH / 8, HEIGHT / 8, 150, -200);
    fill(city.getFireRate(), WIDTH / 8, HEIGHT / 8, 100, 30);
    fill(city.getPoliceMapEffect(), WIDTH / 8, HEIGHT / 8, 100, 30);
    for (int x = 0; x < WIDTH; x += 2) {
      for (int visit = 0; visit <= x / 6; visit++) {
        city.addTraffic(x, 7);
      }
    }
  }

  /** Runs one simulation cycle, which is the only way to get land values. */
  public static void simulate(Micropolis city) {
    city.calculateCenterMass();
    for (int i = 0; i < 32; i++) {
      city.animate();
    }
  }

  private static void fill(int[][] values, int columns, int rows, int step, int start) {
    for (int y = 0; y < rows; y++) {
      for (int x = 0; x < columns; x++) {
        values[y][x] = start + x * step;
      }
    }
  }

  private static void zone(Micropolis city, MicropolisTool tool, int x, int y, boolean powered) {
    tool.beginStroke(city, x, y).apply();
    city.setTilePower(x, y, powered);
  }

  /** An empty, flat city (all dirt) with plenty of money and a seeded random generator. */
  private static Micropolis flatCity() {
    Micropolis city = new Micropolis(new Random(1));
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        city.setTile(x, y, TileConstants.DIRT);
      }
    }
    city.setFunds(1_000_000);
    return city;
  }
}
