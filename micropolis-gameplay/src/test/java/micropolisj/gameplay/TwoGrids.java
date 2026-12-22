package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.LHPOWER;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;

import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.setting.GameMode;

/**
 * Two grids in the modern mode that do not touch, each with a coal plant in its corner: one with
 * 800 conducting tiles, which a plant cannot feed, and one with 100.
 */
final class TwoGrids {
  static final int LARGE_X = 10;
  static final int SMALL_X = 60;
  static final int Y = 10;

  /** The side of a coal plant's grid, and the pool of two plants. */
  private static final int LARGE_WIDTH = 40;

  private static final int LARGE_HEIGHT = 20;
  private static final int SMALL_SIDE = 10;
  static final int POOL = 1400;

  @Getter(AccessLevel.PACKAGE)
  private final CityParts parts = TownFixture.flatParts(1);

  @Getter(AccessLevel.PACKAGE)
  private final PowerGrid grid = parts.getPowerGrid();

  TwoGrids() {
    parts.getSettings().setMode(GameMode.MODERN);
    wires(LARGE_X, LARGE_WIDTH, LARGE_HEIGHT);
    wires(SMALL_X, SMALL_SIDE, SMALL_SIDE);
    plant(LARGE_X, Y);
    plant(SMALL_X, Y);
  }

  private void wires(int left, int width, int height) {
    for (int y = Y; y < Y + height; y++) {
      for (int x = left; x < left + width; x++) {
        parts.getMap().setTile(x, y, LHPOWER);
      }
    }
  }

  void plant(int x, int y) {
    parts.getMap().setTile(x, y, POWERPLANT);
    grid.addPlant(x, y);
  }

  private int powered(int left, int width, int height) {
    int count = 0;
    for (int y = Y; y < Y + height; y++) {
      for (int x = left; x < left + width; x++) {
        if (grid.isPowered(x, y)) {
          count++;
        }
      }
    }
    return count;
  }

  /** The powered tiles of the large and of the small grid. */
  List<Integer> powered() {
    return List.of(
        powered(LARGE_X, LARGE_WIDTH, LARGE_HEIGHT), powered(SMALL_X, SMALL_SIDE, SMALL_SIDE));
  }

  /** Every powered place of the map. */
  List<CityLocation> poweredPlaces() {
    List<CityLocation> places = new ArrayList<>();
    for (int y = 0; y < parts.getMap().getHeight(); y++) {
      for (int x = 0; x < parts.getMap().getWidth(); x++) {
        if (grid.isPowered(x, y)) {
          places.add(new CityLocation(x, y));
        }
      }
    }
    return places;
  }
}
