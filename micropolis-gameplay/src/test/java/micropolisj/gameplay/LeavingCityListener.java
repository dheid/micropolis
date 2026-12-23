package micropolisj.gameplay;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** Stops listening as soon as it hears that the funds changed. */
@RequiredArgsConstructor
final class LeavingCityListener implements CityListener {
  private final CityEvents events;

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    // of no interest
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // of no interest
  }

  @Override
  public void fundsChanged() {
    events.unsubscribe(this);
  }

  @Override
  public void optionsChanged() {
    // of no interest
  }
}
