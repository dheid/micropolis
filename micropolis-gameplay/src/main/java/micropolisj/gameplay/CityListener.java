package micropolisj.gameplay;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/**
 * The listener interface for receiving miscellaneous events that occur in the city. Subscribe an
 * object that implements it with {@link micropolisj.gameplay.view.CityEventSource#subscribe}.
 */
public interface CityListener {
  void cityMessage(MicropolisMessage message, @Nullable CityLocation loc);

  void citySound(Sound sound, CityLocation loc);

  /**
   * Fired whenever the "census" is taken, and the various historical counters have been updated.
   * (Once a month in game.)
   */
  default void censusChanged() {
    // nothing to do
  }

  /** Fired whenever resValve, comValve, or indValve changes. (Twice a month in game.) */
  default void demandChanged() {
    // nothing to do
  }

  /** Fired whenever the city evaluation is recalculated. (Once a year.) */
  default void evaluationChanged() {
    // nothing to do
  }

  /**
   * Fired just before a disaster changes the city, whether the player ordered it or chance brought
   * it, so that a listener can keep the city as it is. It adds nothing to the simulation.
   */
  default void disasterStarting() {
    // nothing to do
  }

  /** Fired whenever the mayor's money changes. */
  void fundsChanged();

  /** Fired whenever autoBulldoze, autoBudget, autoGo, noDisasters, or simSpeed change. */
  void optionsChanged();
}
