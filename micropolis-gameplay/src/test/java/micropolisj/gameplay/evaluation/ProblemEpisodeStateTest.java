package micropolisj.gameplay.evaluation;

import static org.assertj.core.api.Assertions.assertThat;

import com.google.common.primitives.ImmutableIntArray;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.state.StateCursor;
import micropolisj.gameplay.state.StateLayout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** What a checkpoint keeps of a running problem. */
class ProblemEpisodeStateTest {
  private static final CityServices BEFORE = new CityServices(0, 0, 0, 0, 0, 9, 10, 10);
  private static final CityServices AFTER = new CityServices(0, 0, 0, 0, 0, 7, 12, 12);

  /** Two years on the list, none off it, how bad it was and five services of zero. */
  private static final ImmutableIntArray SEEN_TWICE =
      ImmutableIntArray.of(2, 0, 100, 0, 0, 0, 0, 0);

  private final ProblemProgress restored = new ProblemProgress();
  private final List<MicropolisMessage> praise = new ArrayList<>();

  private void solve(CityProblem problem) {
    for (int year = 0; year < 2; year++) {
      praise.addAll(restored.judge(List.of(), Map.of(problem, 10), AFTER));
    }
  }

  /** The numbers of a layout without growth: one problem seen in two years, no other. */
  private static ImmutableIntArray earlierState(CityProblem seen) {
    ImmutableIntArray.Builder numbers = ImmutableIntArray.builder();
    for (CityProblem problem : CityProblem.values()) {
      numbers.add(problem == seen ? 1 : 0);
      if (problem == seen) {
        numbers.addAll(SEEN_TWICE);
      }
    }
    return numbers.build();
  }

  @ParameterizedTest
  @CsvSource({
    "TAXES, TAXES_SOLVED_BY_TAX_CUT",
    "UNEMPLOYMENT, UNEMPLOYMENT_SOLVED_BY_JOBS",
    "HOUSING, HOUSING_SOLVED_BY_HOMES"
  })
  void aCheckpointKeepsWhatTheCityDidBefore(CityProblem problem, MicropolisMessage expected) {
    ProblemProgress progress = new ProblemProgress();
    for (int year = 0; year < 2; year++) {
      progress.judge(List.of(problem), Map.of(problem, 100), BEFORE);
    }
    StateCursor written = StateCursor.writing();
    progress.sync(written);

    restored.sync(StateCursor.reading(written.written(), StateLayout.CURRENT));
    solve(problem);

    assertThat(praise).containsExactly(expected);
  }

  @ParameterizedTest
  @CsvSource({
    "TAXES, TAXES_SOLVED",
    "UNEMPLOYMENT, UNEMPLOYMENT_SOLVED",
    "HOUSING, HOUSING_SOLVED"
  })
  void aCheckpointWithoutGrowthEarnsNoCredit(CityProblem problem, MicropolisMessage expected) {
    restored.sync(StateCursor.reading(earlierState(problem), StateLayout.GREATEST_LOSS));
    solve(problem);

    assertThat(praise).containsExactly(expected);
  }
}
