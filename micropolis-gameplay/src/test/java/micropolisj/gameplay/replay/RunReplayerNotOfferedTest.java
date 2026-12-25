package micropolisj.gameplay.replay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.io.InputStream;
import java.util.List;
import java.util.stream.Stream;
import micropolisj.gameplay.economy.CityLoan;
import micropolisj.gameplay.move.LoanMove;
import micropolisj.gameplay.move.LoggedMove;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.move.ToolMove;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** What the game would silently ignore was never offered to a player. */
class RunReplayerNotOfferedTest {

  static Stream<Arguments> notOffered() {
    return Stream.of(
        arguments(GameMode.CLASSIC, new LoanMove(1)),
        arguments(GameMode.MODERN, new LoanMove(CityLoan.CREDIT_LIMIT + 1)),
        arguments(GameMode.MODERN, new LoanMove(-1)),
        arguments(
            GameMode.CLASSIC,
            new ToolMove(MicropolisTool.WIND, 30, 30, 30, 30, /* straight= */ false)));
  }

  @ParameterizedTest
  @MethodSource("notOffered")
  void refusesWhatTheGameDoesNotOffer(GameMode mode, PlayerMove move) {
    RunRecord record =
        new RunRecord(
            RunStart.NEW_MAP,
            null,
            1,
            2,
            0,
            mode,
            mode.startingRules(),
            List.of(new LoggedMove(1, move)),
            0);
    RunReplayer replayer = new RunReplayer(scenario -> InputStream.nullInputStream());

    ReplayException refused =
        catchThrowableOfType(ReplayException.class, () -> replayer.replay(record, () -> false));

    assertThat(refused.getProblem()).isEqualTo(ReplayProblem.INVALID_MOVE);
  }
}
