package micropolisj.foundation.power;

/**
 * How the device is powered.
 *
 * @param onBattery whether a battery of the device is being drained
 * @param powerSaver whether the player turned on the power saver mode of the system
 */
public record PowerState(boolean onBattery, boolean powerSaver) {

  /** Mains power without power saving, which also stands for "the system says nothing". */
  public static final PowerState MAINS =
      new PowerState(/* onBattery= */ false, /* powerSaver= */ false);
}
