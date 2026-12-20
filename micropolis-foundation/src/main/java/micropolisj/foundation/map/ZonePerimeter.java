package micropolisj.foundation.map;

/**
 * The tiles around a zone of 3 by 3 tiles that touch one of its sides, as offsets from its center,
 * clockwise from the tile north of its west column.
 */
public final class ZonePerimeter {

  public static final int SIZE = 12;

  private static final int[] COLUMNS = {-1, 0, 1, 2, 2, 2, 1, 0, -1, -2, -2, -2};
  private static final int[] ROWS = {-2, -2, -2, -1, 0, 1, 2, 2, 2, 1, 0, -1};

  private ZonePerimeter() {}

  public static int columnOffset(int index) {
    return COLUMNS[index];
  }

  public static int rowOffset(int index) {
    return ROWS[index];
  }
}
