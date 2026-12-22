package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** What makes the grid walk again, although its inputs did not change. */
class PowerGridForgettingTest {
  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);
  private final PowerGrid grid = parts.getPowerGrid();

  PowerGridForgettingTest() {
    for (int x = 10; x < 15; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, 10);
    }
  }

  private void walk() {
    grid.addPlant(10, 10);
    grid.distribute(100);
  }

  private void cutUnseen() {
    parts.getMap().getTiles()[10][12] = TileConstants.DIRT;
  }

  @Test
  void walksAgainAfterItsPowerWasReadFromACheckpoint() {
    StateCursor written = StateCursor.writing();
    grid.sync(written);
    walk();
    grid.sync(StateCursor.reading(written.written(), StateLayout.CURRENT));
    walk();

    assertThat(grid.isPowered(14, 10)).isTrue();
  }

  @Test
  void walksAgainAfterItsSupplyWasReadFromACheckpoint() {
    StateCursor written = StateCursor.writing();
    grid.syncSupply(written);
    walk();
    grid.syncSupply(StateCursor.reading(written.written(), StateLayout.CURRENT));
    walk();

    assertThat(grid.getPowerUse()).isPositive();
  }

  @Test
  void walksAgainForARestoredMap() {
    walk();
    cutUnseen();
    grid.restore();
    walk();

    assertThat(grid.isPowered(14, 10)).isFalse();
  }

  /** Whether the file of an empty city, cut off at its end, opens. */
  private boolean opensBrokenOffFile() {
    byte[] file = TownFixture.flatCity(2).getStorage().toBytes();
    try {
      city.getStorage().open(new ByteArrayInputStream(Arrays.copyOf(file, file.length - 1)));
    } catch (IOException refused) {
      return false;
    }
    return true;
  }

  /** A file that breaks off leaves tiles behind without telling that the map changed. */
  @Test
  void walksAgainAfterAFileThatBrokeOff() {
    walk();
    boolean opened = opensBrokenOffFile();
    walk();

    assertThat(List.of(opened, grid.isPowered(14, 10))).containsExactly(false, false);
  }
}
