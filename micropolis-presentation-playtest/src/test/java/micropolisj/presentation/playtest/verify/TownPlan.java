package micropolisj.presentation.playtest.verify;

import java.util.ArrayList;
import java.util.List;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * The town of the record, as strokes with the year in which the player builds them. The town stands
 * on the open dirt at the east edge of the seed-23 map: a coal plant, three roads joined by a road
 * along the east edge, and bands of zones between the roads and the wires that power them. A zone
 * is a 3 by 3 square centred on its coordinates.
 */
final class TownPlan {

  private static final int PLANT_X = 90;
  private static final int PLANT_Y = 20;
  private static final int ROAD_EAST = 119;
  private static final int WIRE_WEST = 95;
  private static final int WIRE_FIRST_X = 96;
  private static final int WIRE_LAST_X = 117;

  private TownPlan() {}

  /** Every stroke of the town, in the order the player builds it. */
  static List<TownStroke> strokes() {
    List<TownStroke> strokes = new ArrayList<>();
    strokes.add(new TownStroke(0, MicropolisTool.POWERPLANT, PLANT_X, PLANT_Y, PLANT_X, PLANT_Y));
    strokes.add(new TownStroke(0, MicropolisTool.WIRE, PLANT_X + 3, PLANT_Y, WIRE_WEST, PLANT_Y));
    strokes.add(new TownStroke(0, MicropolisTool.WIRE, WIRE_WEST, 16, WIRE_WEST, 32));
    for (int wireRow : new int[] {16, 24, 32}) {
      strokes.add(
          new TownStroke(0, MicropolisTool.WIRE, WIRE_FIRST_X, wireRow, WIRE_LAST_X, wireRow));
    }
    for (int roadRow : new int[] {12, 20, 28}) {
      strokes.add(
          new TownStroke(0, MicropolisTool.ROADS, WIRE_FIRST_X, roadRow, ROAD_EAST, roadRow));
    }
    strokes.add(new TownStroke(0, MicropolisTool.ROADS, ROAD_EAST, 12, ROAD_EAST, 28));
    addRow(strokes, 0, MicropolisTool.RESIDENTIAL, 14, 98, 101, 104, 107);
    addRow(strokes, 0, MicropolisTool.COMMERCIAL, 14, 110);
    addRow(strokes, 0, MicropolisTool.POLICE, 14, 113);
    addRow(strokes, 0, MicropolisTool.FIRE, 14, 116);
    addRow(strokes, 2, MicropolisTool.RESIDENTIAL, 18, 98, 101, 104, 107);
    addRow(strokes, 2, MicropolisTool.COMMERCIAL, 18, 110);
    addRow(strokes, 2, MicropolisTool.INDUSTRIAL, 18, 113, 116);
    addRow(strokes, 4, MicropolisTool.RESIDENTIAL, 22, 98, 101, 104);
    addRow(strokes, 4, MicropolisTool.COMMERCIAL, 22, 107, 110);
    addRow(strokes, 4, MicropolisTool.INDUSTRIAL, 22, 113, 116);
    addRow(strokes, 4, MicropolisTool.INDUSTRIAL, 26, 98, 101, 104, 107, 110);
    addRow(strokes, 6, MicropolisTool.RESIDENTIAL, 30, 98, 101, 104);
    addRow(strokes, 6, MicropolisTool.COMMERCIAL, 30, 107);
    addRow(strokes, 6, MicropolisTool.PARK, 30, 110, 113, 116);
    return List.copyOf(strokes);
  }

  /** The zones of one row of the plan, all at height {@code y}. */
  private static void addRow(
      List<TownStroke> strokes, int year, MicropolisTool tool, int y, int... xs) {
    for (int x : xs) {
      strokes.add(new TownStroke(year, tool, x, y, x, y));
    }
  }

  /** Whether the stroke places a zone, which the recorder checks for power. */
  static boolean isZone(MicropolisTool tool) {
    return switch (tool) {
      case RESIDENTIAL, COMMERCIAL, INDUSTRIAL -> true;
      default -> false;
    };
  }
}
