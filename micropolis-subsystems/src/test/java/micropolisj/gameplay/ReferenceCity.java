package micropolisj.gameplay;

import java.util.Random;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.TileConstants;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.overlay.OverlayGrid;
import micropolisj.gameplay.sprite.AirplaneSprite;
import micropolisj.gameplay.sprite.ExplosionSprite;
import micropolisj.gameplay.sprite.HelicopterSprite;
import micropolisj.gameplay.sprite.MonsterSprite;
import micropolisj.gameplay.sprite.ShipSprite;
import micropolisj.gameplay.sprite.TornadoSprite;
import micropolisj.gameplay.sprite.TrainSprite;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * A small hand-built city in the top left corner of the map, showing what the game draws. Lives in
 * the engine package to place sprites and traffic through the engine's own parts.
 */
public final class ReferenceCity {
  /** Size of the built-up area in tiles. */
  public static final int WIDTH = 24;

  public static final int HEIGHT = 16;

  private final CityParts parts = new CityParts(new Random(1));

  @Getter(AccessLevel.PUBLIC)
  private final City city = new City(parts);

  private ReferenceCity() {}

  /** Land, water, roads, rails, power lines and zones; one zone is unpowered. */
  public static ReferenceCity build() {
    ReferenceCity reference = new ReferenceCity();
    City city = reference.city;
    flatten(city);
    for (int x = 0; x < WIDTH; x++) {
      city.getCityMap().setTile(x, 0, TileConstants.RIVER);
      city.getCityMap().setTile(x, 1, TileConstants.REDGE);
      city.getCityMap().setTile(x, 2, TileConstants.WOODS);
      city.getCityMap().setTile(x, 7, TileConstants.ROADS);
      city.getCityMap().setTile(x, 8, TileConstants.LHRAIL);
      city.getCityMap().setTile(x, 9, TileConstants.LHPOWER);
    }
    // inhabited zones, which give the city a center and therefore land value
    building(city, TileConstants.RZB, 2, 5);
    building(city, TileConstants.CZB, 6, 5);
    zone(city, MicropolisTool.INDUSTRIAL, 10, 5, /* powered= */ true);
    zone(city, MicropolisTool.RESIDENTIAL, 14, 5, /* powered= */ false);
    zone(city, MicropolisTool.FIRE, 18, 5, /* powered= */ true);
    zone(city, MicropolisTool.POLICE, 22, 5, /* powered= */ true);
    zone(city, MicropolisTool.POWERPLANT, 2, 12, /* powered= */ true);
    zone(city, MicropolisTool.NUCLEAR, 7, 12, /* powered= */ true);
    zone(city, MicropolisTool.STADIUM, 12, 12, /* powered= */ true);
    zone(city, MicropolisTool.SEAPORT, 17, 12, /* powered= */ true);
    city.getCityMap().setTile(21, 11, TileConstants.FIRE);
    city.getCityMap().setTile(22, 11, TileConstants.RUBBLE);
    city.getCityMap().setTile(23, 11, TileConstants.FLOOD);
    city.getCityMap().setTile(21, 13, TileConstants.FOUNTAIN);
    city.getCityMap().setTile(22, 13, TileConstants.RADTILE);
    return reference;
  }

  /** Puts a powered 3x3 zone whose center tile is given. */
  private static void building(City city, char center, int x, int y) {
    for (int dy = -1; dy <= 1; dy++) {
      for (int dx = -1; dx <= 1; dx++) {
        city.getCityMap().setTile(x + dx, y + dy, (char) (center + dy * 3 + dx));
      }
    }
    city.getCityMap().setTilePower(x, y, /* power= */ true);
  }

  /** Adds visible trains, ships, planes, monsters, tornadoes and explosions. */
  public void addSprites() {
    Sprite[] sprites = {
      new TrainSprite(parts, 2, 8),
      new ShipSprite(parts, 5, 1, 1),
      new AirplaneSprite(parts, 9, 3),
      new HelicopterSprite(parts, 13, 3),
      new MonsterSprite(parts, 4, 11),
      new TornadoSprite(parts, 10, 12),
      new ExplosionSprite(parts, 15 * 16, 11 * 16)
    };
    for (Sprite sprite : sprites) {
      if (sprite.getFrame() == 0) {
        sprite.setFrame(1);
      }
      parts.getSprites().add(sprite);
    }
  }

  /** Puts a different value into every overlay, rising from left to right. */
  public void addOverlayData() {
    fill(city.getMapSource().overlays().pollution(), 20, 0);
    fill(city.getMapSource().overlays().crime(), 20, 0);
    fill(city.getMapSource().overlays().populationDensity(), 20, 0);
    fill(city.getMapSource().overlays().growthRate(), 150, -200);
    fill(city.getMapSource().overlays().fireCoverage(), 100, 30);
    fill(city.getMapSource().overlays().policeCoverage(), 100, 30);
    for (int x = 0; x < WIDTH; x += 2) {
      for (int visit = 0; visit <= x / 6; visit++) {
        addTraffic(x, 7);
      }
    }
  }

  private void addTraffic(int x, int y) {
    if (parts.getScans().getTraffic().addTrip(x, y, parts.getRandom())) {
      parts.getSprites().sendCopterTo(x, y);
    }
  }

  /** Runs one simulation cycle, which is the only way to get land values. */
  public void simulate() {
    parts.getScans().scanPopulationDensity();
    for (int i = 0; i < 32; i++) {
      city.getSimulation().step().animate();
    }
  }

  private static void fill(OverlayView overlay, int step, int start) {
    OverlayGrid values = (OverlayGrid) overlay;
    for (int y = 0; y < values.getRows(); y++) {
      for (int x = 0; x < values.getColumns(); x++) {
        values.setCell(x, y, start + x * step);
      }
    }
  }

  private static void zone(City city, MicropolisTool tool, int x, int y, boolean powered) {
    tool.beginStroke(city.getToolTarget(), x, y).apply();
    city.getCityMap().setTilePower(x, y, powered);
  }

  /** Makes the city empty and flat (all dirt) with plenty of money. */
  private static void flatten(City city) {
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        city.getCityMap().setTile(x, y, TileConstants.DIRT);
      }
    }
    city.getBudget().setTotalFunds(1_000_000);
  }
}
