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
    Micropolis city = new Micropolis(new Random(seed));
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        city.setTile(x, y, TileConstants.DIRT);
      }
    }
    city.setFunds(1_000_000);
    return city;
  }

  public static ToolResult build(Micropolis city, MicropolisTool tool, int x, int y) {
    return tool.beginStroke(city, x, y).apply();
  }

  public static void buildOk(Micropolis city, MicropolisTool tool, int x, int y) {
    assertThat(build(city, tool, x, y)).as("%s at %d,%d", tool, x, y).isEqualTo(ToolResult.SUCCESS);
  }

  /** A powered town: coal plant, wire, road and nine zones (R, C, I alternating). */
  public static Micropolis town(long seed) {
    Micropolis city = flatCity(seed);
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
      city.animate();
    }
  }

  public static int countTiles(Micropolis city, int fromTile, int toTile) {
    int n = 0;
    for (int y = 0; y < city.getHeight(); y++) {
      for (int x = 0; x < city.getWidth(); x++) {
        int t = city.getTile(x, y) & TileConstants.LOMASK;
        if (t >= fromTile && t <= toTile) {
          n++;
        }
      }
    }
    return n;
  }
}
