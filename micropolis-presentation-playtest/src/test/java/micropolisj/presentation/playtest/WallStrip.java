package micropolisj.presentation.playtest;

import java.awt.Point;
import java.awt.geom.Line2D;
import java.util.List;
import java.util.stream.IntStream;

/** The strip of empty land along the Wall of 1990 (docs/BERLIN.md). */
final class WallStrip {

  private static final List<Point> WALL =
      List.of(
          new Point(63, 0),
          new Point(65, 6),
          new Point(64, 9),
          new Point(58, 15),
          new Point(50, 21),
          new Point(43, 12),
          new Point(37, 25),
          new Point(41, 33),
          new Point(44, 41),
          new Point(44, 52),
          new Point(49, 55),
          new Point(62, 54),
          new Point(73, 57),
          new Point(77, 60),
          new Point(85, 52),
          new Point(99, 62),
          new Point(103, 71),
          new Point(98, 80),
          new Point(110, 91),
          new Point(111, 99));

  private static final double HALF_WIDTH = 1.5;

  private WallStrip() {}

  static boolean contains(Point tile) {
    return IntStream.range(1, WALL.size())
        .anyMatch(i ->
            Line2D.ptSegDist(
                    WALL.get(i - 1).x,
                    WALL.get(i - 1).y,
                    WALL.get(i).x,
                    WALL.get(i).y,
                    tile.x,
                    tile.y)
                <= HALF_WIDTH);
  }
}
