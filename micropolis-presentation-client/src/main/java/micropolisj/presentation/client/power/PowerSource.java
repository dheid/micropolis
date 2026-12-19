package micropolisj.presentation.client.power;

import java.util.function.Consumer;
import micropolisj.foundation.power.PowerState;

/** Tells how the device is powered. Call it on the user interface thread only. */
public interface PowerSource {

  /** Gets the last known state, {@link PowerState#MAINS} as long as nothing is known. */
  PowerState getState();

  /** Tells the listener every later change on the user interface thread. */
  void subscribe(Consumer<PowerState> listener);
}
