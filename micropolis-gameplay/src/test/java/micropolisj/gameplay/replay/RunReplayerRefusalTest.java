package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import micropolisj.gameplay.move.DisasterCaptureMove;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.OptionsMove;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.move.RatesMove;
import micropolisj.gameplay.move.ReloadMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class RunReplayerRefusalTest {

  private static RunRecord record(List<LoggedMove> moves, long framesAfter) {
    return new RunRecord(
        RunStart.NEW_MAP, null, 1, 2, 0, GameMode.CLASSIC, Set.of(), moves, framesAfter);
  }

  private static RunRecord record(PlayerMove move) {
    return record(List.of(new LoggedMove(1, move)), 0);
  }

  private static ReplayProblem problemOf(RunRecord record) {
    RunReplayer replayer = new RunReplayer(scenario -> new ByteArrayInputStream(new byte[3]));
    return catchThrowableOfType(ReplayException.class, () -> replayer.replay(record, () -> false))
        .getProblem();
  }

  static Stream<PlayerMove> impossibleMoves() {
    return Stream.of(
        new ToolMove(MicropolisTool.QUERY, 1, 1, 1, 1, /* straight= */ false),
        new ToolMove(MicropolisTool.ROADS, 1, 1, Integer.MAX_VALUE, 1, /* straight= */ false),
        new ToolMove(MicropolisTool.ROADS, Integer.MIN_VALUE, 1, 1, 1, /* straight= */ false),
        new RatesMove(21, 1, 1, 1),
        new RatesMove(-1, 1, 1, 1),
        new RatesMove(7, Double.NaN, 1, 1),
        new RatesMove(7, 1, 1.5, 1),
        new RatesMove(7, 1, 1, -0.5),
        new LoanMove(Integer.MIN_VALUE),
        new OptionsMove(
            /* autoBulldoze= */ true,
            /* autoBudget= */ true,
            /* autoGo= */ true,
            Speed.NORMAL,
            /* noDisasters= */ true,
            7,
            GameMode.CLASSIC,
            Set.of()));
  }

  @ParameterizedTest
  @MethodSource("impossibleMoves")
  void refusesAMoveThatNoPlayerCanMake(PlayerMove move) {
    assertThat(problemOf(record(move))).isEqualTo(ReplayProblem.INVALID_MOVE);
  }

  @Test
  void refusesAReloadOfAnotherCity() {
    assertThat(problemOf(record(new ReloadMove(1, "0".repeat(64)))))
        .isEqualTo(ReplayProblem.DIVERGED);
  }

  @Test
  void refusesACaptureBeforeADisasterThatNeverCame() {
    assertThat(problemOf(record(new DisasterCaptureMove()))).isEqualTo(ReplayProblem.DIVERGED);
  }

  @Test
  void refusesADamagedScenarioFile() {
    RunRecord scenario =
        new RunRecord(
            RunStart.SCENARIO,
            Scenario.DULLSVILLE,
            1,
            2,
            0,
            GameMode.CLASSIC,
            Set.of(),
            List.of(),
            0);

    assertThat(problemOf(scenario)).isEqualTo(ReplayProblem.FAILED);
  }
}
