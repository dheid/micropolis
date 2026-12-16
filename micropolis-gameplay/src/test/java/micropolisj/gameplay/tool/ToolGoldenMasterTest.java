package micropolisj.gameplay.tool;

import static micropolisj.foundation.map.TileConstants.CHANNEL;
import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.REDGE;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import java.nio.ByteBuffer;
import java.util.zip.CRC32C;
import java.util.zip.Checksum;
import micropolisj.foundation.map.Tiles;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import org.junit.jupiter.api.Test;

/**
 * Pins what every building tool does on every tile, with and without auto-bulldozing, and on water
 * next to every possible neighbour, so that restructuring the tools cannot change their outcome.
 */
class ToolGoldenMasterTest {

  private static final int X = 30;
  private static final int Y = 30;
  private static final int[][] NEIGHBOURS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

  private final City city = TownFixture.flatCity(7);
  private final Checksum digest = new CRC32C();

  private void clearSite() {
    for (int y = Y - 3; y <= Y + 8; y++) {
      for (int x = X - 3; x <= X + 8; x++) {
        city.getCityMap().setTile(x, y, DIRT);
      }
    }
    city.getBudget().setTotalFunds(1_000_000);
  }

  private void record(MicropolisTool tool) {
    ToolResult result = tool.beginStroke(city.getToolTarget(), X, Y).apply();
    ByteBuffer outcome = ByteBuffer.allocate(8 + 2 * 12 * 12);
    outcome.putInt(result.name().hashCode()).putInt(city.getBudget().getTotalFunds());
    for (int y = Y - 3; y <= Y + 8; y++) {
      for (int x = X - 3; x <= X + 8; x++) {
        outcome.putChar(city.getCityMap().getTile(x, y));
      }
    }
    digest.update(outcome.array(), 0, outcome.capacity());
  }

  private void recordOnEveryTile(MicropolisTool tool) {
    for (int tile = 0; Tiles.get(tile) != null; tile++) {
      clearSite();
      city.getCityMap().setTile(X, Y, (char) tile);
      record(tool);
    }
  }

  private void recordOnWaterNextToEveryTile(MicropolisTool tool) {
    for (char water : new char[] {RIVER, REDGE, CHANNEL}) {
      for (int[] offset : NEIGHBOURS) {
        for (int tile = 0; Tiles.get(tile) != null; tile++) {
          clearSite();
          city.getCityMap().setTile(X, Y, water);
          city.getCityMap().setTile(X + offset[0], Y + offset[1], (char) tile);
          record(tool);
        }
      }
    }
  }

  @Test
  void toolsChangeMapAndFundsAsRecorded() {
    for (boolean autoBulldoze : new boolean[] {true, false}) {
      if (city.getSettings().getOptions().autoBulldoze() != autoBulldoze) {
        city.getSettings().toggleAutoBulldoze();
      }
      for (MicropolisTool tool : MicropolisTool.values()) {
        if (tool != MicropolisTool.QUERY) {
          recordOnEveryTile(tool);
          recordOnWaterNextToEveryTile(tool);
        }
      }
    }

    assertThat(digest.getValue()).isEqualTo(356_142_521L);
  }
}
