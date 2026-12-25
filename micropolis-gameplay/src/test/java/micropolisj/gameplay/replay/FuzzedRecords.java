package micropolisj.gameplay.replay;

import static java.util.stream.Collectors.toSet;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.move.CaptureMove;
import micropolisj.gameplay.move.DisasterCaptureMove;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.move.KeywordMove;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.gameplay.move.RedoMove;
import micropolisj.gameplay.move.ReloadMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.move.UndoMove;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.tool.MicropolisTool;

/**
 * Builds a record of any moves from bytes: all that the constructors let through, mostly near what
 * a player can do, so that many reach the city. The bytes read as zeros once they are used up.
 */
final class FuzzedRecords {

  private static final int MAX_MOVES = 24;
  private final FuzzedBytes bytes;

  private FuzzedRecords(byte[] content) {
    bytes = new FuzzedBytes(content);
  }

  static RunRecord from(byte[] content) {
    return new FuzzedRecords(content).record();
  }

  private RunRecord record() {
    RunStart start = bytes.pick(RunStart.values());
    Scenario scenario = start == RunStart.SCENARIO ? bytes.pick(Scenario.values()) : null;
    long seed = bytes.number();
    int level = GameLevel.MIN_LEVEL + bytes.below(GameLevel.MAX_LEVEL - GameLevel.MIN_LEVEL + 1);
    GameMode mode = bytes.pick(GameMode.values());
    Set<CityRule> rules = rules(mode);
    List<LoggedMove> moves =
        Stream.generate(() -> new LoggedMove(bytes.frames(), move()))
            .limit(bytes.below(MAX_MOVES))
            .toList();
    return new RunRecord(start, scenario, seed, 1, level, mode, rules, moves, bytes.frames());
  }

  private PlayerMove move() {
    return switch (bytes.below(4)) {
      case 0 -> bytes.pick(new UndoMove(), new RedoMove(), new KeywordMove(), new CaptureMove());
      case 1 -> setting();
      case 2 ->
          bytes.pick(
              new DisasterMove(bytes.pick(Disaster.values())),
              new DisasterCaptureMove(),
              new ReloadMove(bytes.number(), "0".repeat(64)),
              options());
      default -> stroke();
    };
  }

  private PlayerMove setting() {
    return bytes.flag()
        ? new LoanMove(bytes.anyInt(20_000))
        : new RatesMove(bytes.anyInt(24), bytes.share(), bytes.share(), bytes.share());
  }

  private PlayerMove stroke() {
    return new ToolMove(
        bytes.pick(MicropolisTool.values()),
        bytes.anyInt(128),
        bytes.anyInt(128),
        bytes.anyInt(128),
        bytes.anyInt(128),
        bytes.flag());
  }

  private PlayerMove options() {
    GameMode mode = bytes.pick(GameMode.values());
    return new OptionsMove(
        bytes.flag(),
        bytes.flag(),
        bytes.flag(),
        bytes.pick(Speed.values()),
        bytes.flag(),
        bytes.anyInt(4),
        mode,
        rules(mode));
  }

  private Set<CityRule> rules(GameMode mode) {
    int switched = bytes.below(CityRule.values().length);
    return bytes.flag()
        ? mode.startingRules()
        : Stream.of(CityRule.values()).skip(switched).collect(toSet());
  }
}
