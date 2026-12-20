package micropolisj.presentation.client.power;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.setting.InterpolationMode;
import micropolisj.presentation.client.setting.BatterySaver;

/**
 * Decides from the choice of the player and the power of the device whether the game saves battery,
 * and tells the measures that do the saving. Call it on the user interface thread only, as the
 * {@link PowerSource} does.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class BatterySaving {
  private final PowerSource power;
  private final Supplier<BatterySaver> choice;
  private final List<Consumer<Boolean>> measures;

  /**
   * Applies the measures whenever the power of the device changes; {@link #apply()} does it after
   * the choice changed.
   */
  public static BatterySaving following(
      PowerSource power, Supplier<BatterySaver> choice, List<Consumer<Boolean>> measures) {
    BatterySaving saving = new BatterySaving(power, choice, List.copyOf(measures));
    power.subscribe(state -> saving.apply());
    return saving;
  }

  /** The way the large map scales its pictures: without smoothing while saving. */
  public static InterpolationMode interpolation(InterpolationMode chosen, boolean saving) {
    return saving ? InterpolationMode.NEAREST_NEIGHBOR : chosen;
  }

  /** Whether the game saves battery now. */
  public boolean isActive() {
    return choice.get().isActiveOn(power.getState());
  }

  /** Tells every measure whether to save battery now. */
  public void apply() {
    boolean saving = isActive();
    measures.forEach(measure -> measure.accept(saving));
  }
}
