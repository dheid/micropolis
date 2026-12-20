package micropolisj.presentation.client.power;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import micropolisj.foundation.power.PowerState;

/** A {@link PowerSource} whose state a test changes. */
final class FakePowerSource implements PowerSource {
  private final List<Consumer<PowerState>> listeners = new ArrayList<>();
  private PowerState state = PowerState.MAINS;

  @Override
  public PowerState getState() {
    return state;
  }

  @Override
  public void subscribe(Consumer<PowerState> listener) {
    listeners.add(listener);
  }

  /** The device is powered as given from now on. */
  void change(PowerState newState) {
    state = newState;
    listeners.forEach(listener -> listener.accept(newState));
  }
}
