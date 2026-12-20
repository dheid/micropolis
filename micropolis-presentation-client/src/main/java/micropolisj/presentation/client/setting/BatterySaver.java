package micropolisj.presentation.client.setting;

import micropolisj.foundation.power.PowerState;

/** When the game saves battery by drawing less, which the player chooses. */
public enum BatterySaver {
  OFF,

  /** While the device drains its battery or its system runs in a power saver mode. */
  ON_BATTERY,
  ALWAYS;

  /** Whether the game saves battery with this choice while the device is powered as given. */
  public boolean isActiveOn(PowerState power) {
    return switch (this) {
      case OFF -> false;
      case ON_BATTERY -> power.onBattery() || power.powerSaver();
      case ALWAYS -> true;
    };
  }
}
