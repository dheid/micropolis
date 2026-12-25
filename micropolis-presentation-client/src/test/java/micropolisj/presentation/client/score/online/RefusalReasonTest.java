package micropolisj.presentation.client.score.online;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.replay.ReplayProblem;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RefusalReasonTest {

  @ParameterizedTest
  @CsvSource({
    "TOO_LONG, TOO_LONG",
    "STOPPED, TIMEOUT",
    "INVALID_MOVE, IMPOSSIBLE_MOVE",
    "DIVERGED, IMPOSSIBLE_MOVE",
    "FAILED, DAMAGED"
  })
  void namesEveryProblemOfAReplay(ReplayProblem problem, RefusalReason reason) {
    assertThat(RefusalReason.from(problem)).isEqualTo(reason);
  }
}
