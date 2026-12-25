package micropolisj.presentation.playtest.verify;

import java.io.InputStream;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.replay.ReplayException;
import micropolisj.gameplay.replay.RunRecord;
import micropolisj.gameplay.replay.RunReplayer;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;

/** Records of runs as players could submit them. */
final class Runs {

  /** A year of 48 weeks of 16 steps of 2 frames. */
  static final long YEAR = 48L * 16 * 2;

  /** A run on a new map of which the player does nothing but what the moves say. */
  static RunRecord newMap(long frames, LoggedMove... moves) {
    return new RunRecord(
        RunStart.NEW_MAP,
        /* scenario= */ null,
        /* seed= */ 5,
        /* id= */ 7,
        /* level= */ 0,
        GameMode.MODERN,
        Set.copyOf(GameMode.MODERN.startingRules()),
        List.of(moves),
        frames);
  }

  /** A coal power plant, a road and homes along a power line, which give a run some points. */
  static LoggedMove[] town() {
    Stream<LoggedMove> homes =
        IntStream.range(0, 8)
            .mapToObj(number -> stroke(MicropolisTool.RESIDENTIAL, 16 + 3 * number, 23));
    return Stream.concat(
            Stream.of(
                stroke(MicropolisTool.POWERPLANT, 12, 23),
                stroke(MicropolisTool.WIRE, 14, 23, 40, 23),
                stroke(MicropolisTool.ROADS, 14, 25, 40, 25)),
            homes)
        .toArray(LoggedMove[]::new);
  }

  /** Makes the strokes of {@link #town} with the hand, which notes them. */
  static void build(PlayerHand hand) {
    for (LoggedMove logged : town()) {
      ToolMove move = (ToolMove) logged.move();
      hand.stroke(move.tool(), move.startX(), move.startY(), move.endX(), move.endY());
    }
  }

  static LoggedMove stroke(MicropolisTool tool, int x, int y) {
    return stroke(tool, x, y, x, y);
  }

  static LoggedMove stroke(MicropolisTool tool, int x, int y, int endX, int endY) {
    return new LoggedMove(0, new ToolMove(tool, x, y, endX, endY, /* straight= */ true));
  }

  /** The points after the given number of years, as a replay computes them. */
  static int pointsAfter(RunRecord record, int years) {
    try {
      return Math.toIntExact(
          new RunReplayer(scenario -> InputStream.nullInputStream())
              .replay(record, () -> false)
              .run()
              .years()
              .get(years - 1)
              .points());
    } catch (ReplayException e) {
      throw new IllegalStateException(e);
    }
  }

  private Runs() {}
}
