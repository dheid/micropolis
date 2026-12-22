package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/**
 * A city file that breaks off leaves its tiles behind, so the map counts as changed and whatever
 * was derived from it is made anew.
 */
class FailedLoadTest {
  /** A number that no tile has. */
  private static final char UNKNOWN_TILE = 960;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  /** Whether the file, cut off at its end, opens. */
  private boolean opensBrokenOff(byte[] file) {
    try {
      city.getStorage().open(new ByteArrayInputStream(Arrays.copyOf(file, file.length - 1)));
    } catch (IOException refused) {
      return false;
    }
    return true;
  }

  private static byte[] town() {
    return TownFixture.town(2).getStorage().toBytes();
  }

  /**
   * The file of an empty city with an unknown number as its first tile, found as the first byte in
   * which the files of two cities differ that differ in that tile only.
   */
  private static byte[] fileWithAnUnknownTile() {
    City other = TownFixture.flatCity(2);
    byte[] file = other.getStorage().toBytes();
    other.getCityMap().getTiles()[0][0] = TileConstants.RIVER;
    int lowByte = Arrays.mismatch(file, other.getStorage().toBytes());
    ByteBuffer.wrap(file).putShort(lowByte - 1, (short) UNKNOWN_TILE);
    return file;
  }

  @Test
  void countsAChangeOfTheRoads() {
    int before = parts.getMap().getRoadChanges();
    boolean opened = opensBrokenOff(town());

    assertThat(List.of(opened, parts.getMap().getRoadChanges() > before))
        .containsExactly(false, true);
  }

  @Test
  void tellsTheListenersOfTheMap() {
    CountingMapListener listener = new CountingMapListener();
    parts.getMapEvents().subscribe(listener);
    opensBrokenOff(town());

    assertThat(listener.getWholeMapChanges()).hasValue(1);
  }

  @Test
  void leavesNoUnknownTileForTheListenersToShow() {
    opensBrokenOff(fileWithAnUnknownTile());

    assertThat(parts.getMap().getTile(0, 0)).isEqualTo(TileConstants.DIRT);
  }
}
