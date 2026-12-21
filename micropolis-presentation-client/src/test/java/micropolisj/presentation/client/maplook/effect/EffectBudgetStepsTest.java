package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.EffectQuality;
import org.junit.jupiter.api.Test;

class EffectBudgetStepsTest {
  private static final double SLOW = 30;
  private static final double FAST = 10;
  private final EffectBudget budget = new EffectBudget();

  @Test
  void stepsDownOneLevelAfterSlowFrames() {
    budget.showFrameAverage(SLOW);

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.LOW);
  }

  @Test
  void staysWhereItIsAfterFastFrames() {
    budget.showFrameAverage(FAST);

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.HIGH);
  }

  @Test
  void callsAFrameTimeOfExactlyTheLimitFast() {
    budget.showFrameAverage(EffectBudget.SLOW_FRAME_MILLIS);

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.HIGH);
  }

  @Test
  void stepsDownAgainAfterMoreSlowFrames() {
    budget.showFrameAverage(SLOW);
    budget.showFrameAverage(SLOW);

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.OFF);
  }

  @Test
  void stopsAtTheOffQuality() {
    budget.showFrameAverage(SLOW);
    budget.showFrameAverage(SLOW);
    budget.showFrameAverage(SLOW);

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.OFF);
  }

  @Test
  void stepsDownFromTheLevelTheBatterySaverAllows() {
    budget.setBatterySaving(/* batterySaving= */ true);
    budget.showFrameAverage(SLOW);

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.OFF);
  }

  @Test
  void doesNotStepUpAgainWhenFramesGetFast() {
    budget.showFrameAverage(SLOW);
    budget.showFrameAverage(FAST);

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.LOW);
  }

  @Test
  void stepsUpAgainWhenThePlayerChooses() {
    budget.showFrameAverage(SLOW);
    budget.reset();

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.HIGH);
  }
}
