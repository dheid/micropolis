package micropolisj.engine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.engine.map.TileConstants;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.engine.tool.ToolResult;

/** Builds small, reproducible cities for tests. */
public final class TestTown {

  private TestTown() {}

  /** An empty, flat city (all dirt) with plenty of money and a seeded random generator. */
  public static Micropolis flatCity(long seed) {
    return new Micropolis(flatParts(seed));
  }

  /** The parts of a city as {@link #flatCity} makes it. */
  public static CityParts flatParts(long seed) {
    CityParts parts = new CityParts(new Random(seed));
    CityMap map = parts.getMap();
    for (int y = 0; y < map.getHeight(); y++) {
      for (int x = 0; x < map.getWidth(); x++) {
        map.setTile(x, y, TileConstants.DIRT);
      }
    }
    parts.getFinances().getBudget().setTotalFunds(1_000_000);
    return parts;
  }

  public static ToolResult build(Micropolis city, MicropolisTool tool, int x, int y) {
    return tool.beginStroke(city.getToolTarget(), x, y).apply();
  }

  public static void buildOk(Micropolis city, MicropolisTool tool, int x, int y) {
    assertThat(build(city, tool, x, y)).as("%s at %d,%d", tool, x, y).isEqualTo(ToolResult.SUCCESS);
  }

  /** A powered town: coal plant, wire, road and nine zones (R, C, I alternating). */
  public static Micropolis town(long seed) {
    return buildTown(flatCity(seed));
  }

  /** The parts of the town of {@link #town}, for tests that need the parts themselves. */
  static CityParts townParts(long seed) {
    CityParts parts = flatParts(seed);
    buildTown(new Micropolis(parts));
    return parts;
  }

  /** Builds the town of {@link #town} on a flat city. */
  public static Micropolis buildTown(Micropolis city) {
    buildOk(city, MicropolisTool.POWERPLANT, 20, 24);
    for (int x = 23; x < 60; x++) {
      buildOk(city, MicropolisTool.WIRE, x, 25);
    }
    for (int x = 20; x < 60; x++) {
      buildOk(city, MicropolisTool.ROADS, x, 21);
    }
    MicropolisTool[] zones = {
      MicropolisTool.RESIDENTIAL, MicropolisTool.COMMERCIAL, MicropolisTool.INDUSTRIAL
    };
    for (int i = 0; i < 9; i++) {
      buildOk(city, zones[i % 3], 25 + i * 4, 23);
    }
    return city;
  }

  public static void tick(Micropolis city, int ticks) {
    for (int i = 0; i < ticks; i++) {
      city.getSimulation().step().animate();
    }
  }

  public static int countTiles(Micropolis city, int fromTile, int toTile) {
    return countTiles(city.getCityMap().getTiles(), fromTile, toTile);
  }

  public static int countTiles(char[][] tiles, int fromTile, int toTile) {
    int n = 0;
    for (char[] row : tiles) {
      for (char tile : row) {
        int t = tile & TileConstants.LOMASK;
        if (t >= fromTile && t <= toTile) {
          n++;
        }
      }
    }
    return n;
  }
}
