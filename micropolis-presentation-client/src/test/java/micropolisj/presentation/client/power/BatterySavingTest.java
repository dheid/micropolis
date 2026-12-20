package micropolisj.presentation.client.power;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.power.PowerState;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.presentation.client.setting.BatterySaver;
import org.junit.jupiter.api.Test;

/** The decision to save battery and the way it reaches the measures. */
class BatterySavingTest {
  private static final PowerState BATTERY =
      new PowerState(/* onBattery= */ true, /* powerSaver= */ false);

  private final FakePowerSource power = new FakePowerSource();
  private final List<Boolean> told = new ArrayList<>();
  private BatterySaver choice = BatterySaver.ON_BATTERY;
  private final BatterySaving saving =
      BatterySaving.following(power, () -> choice, List.of(told::add));

  @Test
  void savesWhileTheDeviceDrainsItsBatteryAndTheChoiceIsOnBattery() {
    power.change(BATTERY);

    assertThat(saving.isActive()).isTrue();
  }

  @Test
  void savesNothingOnMainsPowerWithTheChoiceOnBattery() {
    assertThat(saving.isActive()).isFalse();
  }

  @Test
  void savesOnMainsPowerWithTheChoiceAlways() {
    choice = BatterySaver.ALWAYS;

    assertThat(saving.isActive()).isTrue();
  }

  @Test
  void savesNothingOnBatteryWithTheChoiceOff() {
    choice = BatterySaver.OFF;
    power.change(BATTERY);

    assertThat(saving.isActive()).isFalse();
  }

  @Test
  void tellsTheMeasuresWhenTheDeviceGoesOnBattery() {
    power.change(BATTERY);

    assertThat(told).containsExactly(true);
  }

  @Test
  void tellsTheMeasuresWhenTheDeviceIsPluggedInAgain() {
    power.change(BATTERY);
    power.change(PowerState.MAINS);

    assertThat(told).containsExactly(true, false);
  }

  @Test
  void tellsTheMeasuresTheChoiceOnDemand() {
    choice = BatterySaver.ALWAYS;
    saving.apply();

    assertThat(told).containsExactly(true);
  }

  @Test
  void tellsNothingBeforeSomethingChanges() {
    assertThat(told).isEmpty();
  }

  @Test
  void drawsWithoutSmoothingWhileSaving() {
    assertThat(BatterySaving.interpolation(InterpolationMode.BILINEAR, /* saving= */ true))
        .isEqualTo(InterpolationMode.NEAREST_NEIGHBOR);
  }

  @Test
  void keepsTheChosenSmoothingOtherwise() {
    assertThat(BatterySaving.interpolation(InterpolationMode.BILINEAR, /* saving= */ false))
        .isEqualTo(InterpolationMode.BILINEAR);
  }
}
