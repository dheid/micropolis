package micropolisj.foundation.power;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PowerStateTest {

  @Test
  void assumesMainsPowerWithoutSavingWhenNothingIsKnown() {
    assertThat(PowerState.MAINS)
        .isEqualTo(new PowerState(/* onBattery= */ false, /* powerSaver= */ false));
  }
}
