package micropolisj.gameplay.replay;

import static com.google.common.base.Preconditions.checkArgument;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.MoveLog;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.jspecify.annotations.Nullable;

/**
 * Reads the content of a run. What it cannot take it answers with an {@link
 * IllegalArgumentException}, and content that ends too early with the exception of the buffer.
 */
final class RunReading {

  private final ByteBuffer content;
  private final MoveReading moves;

  RunReading(ByteBuffer content) {
    this.content = content;
    this.moves = new MoveReading(content);
  }

  SavedRun savedRun() {
    int format = content.get();
    checkArgument(format == MoveCodes.FORMAT, "unknown format: %s", format);
    int simulation = Math.toIntExact(Numbers.read(content));
    RunStart start = start(Numbers.read(content));
    Scenario scenario = scenario(content.get());
    long seed = content.getLong();
    long id = content.getLong();
    int level = content.get();
    GameMode mode = moves.mode();
    Set<CityRule> rules = moves.rules();
    long framesAfter = Numbers.read(content);
    return new SavedRun(
        simulation,
        new RunRecord(start, scenario, seed, id, level, mode, rules, loggedMoves(), framesAfter));
  }

  private List<LoggedMove> loggedMoves() {
    long count = Numbers.read(content);
    checkArgument(count >= 0 && count <= MoveLog.MAX_MOVES, "too many moves: %s", count);
    List<LoggedMove> read = new ArrayList<>();
    for (long i = 0; i < count; i++) {
      read.add(new LoggedMove(Numbers.read(content), moves.move()));
    }
    return read;
  }

  private static RunStart start(long number) {
    for (RunStart start : EnumSet.allOf(RunStart.class)) {
      if (start.getNumber() == number) {
        return start;
      }
    }
    throw new IllegalArgumentException("unknown start of a run: " + number);
  }

  private static @Nullable Scenario scenario(int classicId) {
    if (classicId == 0) {
      return null;
    }
    return Scenario.ofClassicId(classicId)
        .orElseThrow(() -> new IllegalArgumentException("unknown scenario: " + classicId));
  }
}
