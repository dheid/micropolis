package micropolisj.presentation.client.power;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.power.PowerState;
import org.junit.jupiter.api.Test;

class PolledPowerSourceTest {
  private static final PowerState BATTERY =
      new PowerState(/* onBattery= */ true, /* powerSaver= */ false);

  private final List<Runnable> background = new ArrayList<>();
  private final List<PowerState> told = new ArrayList<>();
  private PowerState system = BATTERY;
  private Instant now = Instant.EPOCH;
  private int reads;
  private final PolledPowerSource power =
      new PolledPowerSource(this::read, () -> now, background::add, Runnable::run);

  private PowerState read() {
    reads++;
    return system;
  }

  private void start() {
    power.subscribe(told::add);
    power.askIfDue();
    runBackground();
  }

  private void pass(Duration time) {
    now = now.plus(time);
    power.askIfDue();
    runBackground();
  }

  private void runBackground() {
    List.copyOf(background).forEach(Runnable::run);
    background.clear();
  }

  @Test
  void knowsTheStateOfTheSystemFromTheStart() {
    start();

    assertThat(power.getState()).isEqualTo(BATTERY);
  }

  @Test
  void asksTheSystemInTheBackground() {
    power.askIfDue();

    assertThat(reads).isZero();
  }

  @Test
  void tellsAChangeWithinAMinute() {
    start();
    system = PowerState.MAINS;

    pass(Duration.ofMinutes(1));

    assertThat(told).containsExactly(BATTERY, PowerState.MAINS);
  }

  @Test
  void tellsNothingWhileTheStateStays() {
    start();

    pass(Duration.ofMinutes(1));

    assertThat(told).containsExactly(BATTERY);
  }

  @Test
  void leavesTheSystemAloneInBetween() {
    start();

    pass(Duration.ofSeconds(50));

    assertThat(reads).isOne();
  }
}
