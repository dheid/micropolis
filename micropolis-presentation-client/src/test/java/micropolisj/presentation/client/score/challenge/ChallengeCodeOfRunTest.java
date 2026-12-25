package micropolisj.presentation.client.score.challenge;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.score.ScoreCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ChallengeCodeOfRunTest {

  private static RunState run(RunStart start) {
    return new RunState(4, start, 77, 0, 2, GameMode.CLASSIC, Set.of(), List.of());
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = "SCENARIO")
  void takesTheStartOfTheRun(RunStart start) {
    assertThat(
            ChallengeCode.fromRun(run(start), /* aided= */ false, ScoreCategory.AFTER_50_YEARS, 12))
        .contains(new ChallengeCode(77, 2, GameMode.CLASSIC, ScoreCategory.AFTER_50_YEARS, 12));
  }

  @Test
  void hasNoneForARunWithAids() {
    assertThat(
            ChallengeCode.fromRun(
                run(RunStart.NEW_MAP), /* aided= */ true, ScoreCategory.AFTER_50_YEARS, 12))
        .isEmpty();
  }

  @Test
  void hasNoneForAScenario() {
    assertThat(
            ChallengeCode.fromRun(
                run(RunStart.SCENARIO), /* aided= */ false, ScoreCategory.AFTER_50_YEARS, 12))
        .isEmpty();
  }

  @ParameterizedTest
  @EnumSource(names = {"SCENARIO", "WEEKLY"})
  void hasNoneForACategoryThatNoOrdinaryMapPlays(ScoreCategory category) {
    assertThat(ChallengeCode.fromRun(run(RunStart.NEW_MAP), /* aided= */ false, category, 12))
        .isEmpty();
  }
}
