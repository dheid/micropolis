package micropolisj.gameplay.replay;

import static micropolisj.gameplay.setting.CityRule.MUNICIPAL_LOAN;

import java.util.Arrays;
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
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.tool.MicropolisTool;
import org.jspecify.annotations.Nullable;

/** Records with every kind of move and every value a move can name. */
final class CodecRuns {

  private CodecRuns() {}

  static List<PlayerMove> everyMove() {
    Stream<PlayerMove> tools =
        Arrays.stream(MicropolisTool.values())
            .filter(MicropolisTool::changesCity)
            .map(tool -> new ToolMove(tool, -3, 99, 130, 7, /* straight= */ true));
    Stream<PlayerMove> disasters = Arrays.stream(Disaster.values()).map(DisasterMove::new);
    Stream<PlayerMove> speeds = Arrays.stream(Speed.values()).map(CodecRuns::options);
    Stream<PlayerMove> others =
        Stream.of(
            new UndoMove(),
            new RedoMove(),
            new RatesMove(20, 0.25, 1.0, 0.0),
            new LoanMove(-500),
            new KeywordMove(),
            new CaptureMove(),
            new DisasterCaptureMove(),
            new ReloadMove(-7L, "0123456789abcdef".repeat(4)));
    return Stream.of(tools, disasters, speeds, others).flatMap(each -> each).toList();
  }

  private static PlayerMove options(Speed speed) {
    return new OptionsMove(
        /* autoBulldoze= */ true,
        /* autoBudget= */ false,
        /* autoGo= */ true,
        speed,
        /* noDisasters= */ false,
        2,
        GameMode.CLASSIC,
        Set.of(MUNICIPAL_LOAN));
  }

  static SavedRun newMap(List<PlayerMove> moves) {
    return new SavedRun(
        SimulationVersion.CURRENT, run(RunStart.NEW_MAP, /* scenario= */ null, logged(moves)));
  }

  static SavedRun scenario() {
    return new SavedRun(
        7, run(RunStart.SCENARIO, Scenario.BERLIN, logged(List.of(new UndoMove()))));
  }

  static List<LoggedMove> logged(List<PlayerMove> moves) {
    return moves.stream().map(move -> new LoggedMove(3, move)).toList();
  }

  static RunRecord run(RunStart start, @Nullable Scenario scenario, List<LoggedMove> moves) {
    return new RunRecord(
        start,
        scenario,
        -123_456_789L,
        4711,
        1,
        GameMode.MODERN,
        GameMode.MODERN.startingRules(),
        moves,
        1234);
  }
}
