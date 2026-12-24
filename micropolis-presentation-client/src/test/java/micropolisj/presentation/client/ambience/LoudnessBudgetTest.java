package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Map;
import org.junit.jupiter.api.Test;

class LoudnessBudgetTest {
  private static final Map<String, Float> SIX =
      Map.of("a", 1f, "b", 0.9f, "c", 0.8f, "d", 0.7f, "e", 0.5f, "f", 0.45f);

  private final LoudnessBudget budget = new LoudnessBudget();

  private static double powerOf(Map<String, Float> levels) {
    return levels.values().stream().mapToDouble(level -> level * level).sum();
  }

  @Test
  void leavesOutTheSoftestLoopWhenThereAreTooMany() {
    assertThat(budget.share(SIX, 5)).containsOnlyKeys("a", "b", "c", "d", "e");
  }

  @Test
  void givesAllLoopsTogetherThePowerOfOne() {
    assertThat(powerOf(budget.share(SIX, 5))).isCloseTo(1, within(0.001));
  }

  @Test
  void makesNothingLouder() {
    assertThat(budget.share(Map.of("a", 0.4f), 5)).isEqualTo(Map.of("a", 0.4f));
  }

  @Test
  void leavesOutWhatWouldNotBeHeard() {
    assertThat(budget.share(Map.of("a", 0.4f, "b", 0.04f), 5)).containsOnlyKeys("a");
  }

  @Test
  void keepsALoopThatPlaysBeforeOneThatIsHardlyLouder() {
    budget.share(Map.of("a", 1f, "b", 0.9f, "c", 0.8f, "d", 0.7f, "f", 0.45f), 5);

    assertThat(budget.share(SIX, 5)).containsKey("f").doesNotContainKey("e");
  }

  @Test
  void keepsOnlyTheLoudestOverEmptyLand() {
    assertThat(budget.shareQuietly(Map.of("a", 0.2f, "b", 0.3f))).isEqualTo(Map.of("b", 0.3f));
  }

  @Test
  void keepsItQuiet() {
    assertThat(budget.shareQuietly(Map.of("a", 0.8f)))
        .isEqualTo(Map.of("a", LoudnessBudget.QUIET_LEVEL));
  }
}
