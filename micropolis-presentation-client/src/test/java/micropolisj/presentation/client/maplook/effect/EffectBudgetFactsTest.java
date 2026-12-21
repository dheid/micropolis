package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.presentation.client.setting.EffectQuality;
import org.junit.jupiter.api.Test;

class EffectBudgetFactsTest {
  private final EffectBudget budget = new EffectBudget();

  @Test
  void allowsTheHighQualityWithAGpuOffBattery() {
    assertThat(budget.ceiling()).isEqualTo(EffectQuality.HIGH);
  }

  @Test
  void allowsOnlyTheOffQualityWithoutAGpu() {
    budget.setGpu(/* gpu= */ false);

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.OFF);
  }

  @Test
  void allowsTheLowQualityWhileTheBatterySaverIsOn() {
    budget.setBatterySaving(/* batterySaving= */ true);

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.LOW);
  }

  @Test
  void allowsTheHighQualityAgainWhenTheBatterySaverEnds() {
    budget.setBatterySaving(/* batterySaving= */ true);
    budget.setBatterySaving(/* batterySaving= */ false);

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.HIGH);
  }

  @Test
  void keepsTheLackOfAGpuWhenThePlayerChooses() {
    budget.setGpu(/* gpu= */ false);
    budget.reset();

    assertThat(budget.ceiling()).isEqualTo(EffectQuality.OFF);
  }
}
