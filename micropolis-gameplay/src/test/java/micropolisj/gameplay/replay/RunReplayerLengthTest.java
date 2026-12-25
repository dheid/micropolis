package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.io.InputStream;
import java.util.List;
import java.util.Set;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

class RunReplayerLengthTest {

  private static RunRecord record(List<LoggedMove> moves, long framesAfter) {
    return new RunRecord(
        RunStart.NEW_MAP, null, 1, 2, 0, GameMode.CLASSIC, Set.of(), moves, framesAfter);
  }

  private static ReplayProblem problemOf(RunRecord record) {
    RunReplayer replayer = new RunReplayer(scenario -> InputStream.nullInputStream());
    return catchThrowableOfType(ReplayException.class, () -> replayer.replay(record, () -> false))
        .getProblem();
  }

  @Test
  void refusesARunThatLastsTooLong() {
    assertThat(problemOf(record(List.of(), Long.MAX_VALUE))).isEqualTo(ReplayProblem.TOO_LONG);
  }

  @Test
  void refusesFramesThatOnlyTogetherAreTooMany() {
    LoggedMove late = new LoggedMove(Long.MAX_VALUE, new LoanMove(1));

    assertThat(problemOf(record(List.of(late, late), 0))).isEqualTo(ReplayProblem.TOO_LONG);
  }

  @Test
  void refusesARunLongerThanSixtyYears() {
    long frames = 61L * RandomPlayer.FRAMES_PER_YEAR;

    assertThat(problemOf(record(List.of(), frames))).isEqualTo(ReplayProblem.TOO_LONG);
  }
}
