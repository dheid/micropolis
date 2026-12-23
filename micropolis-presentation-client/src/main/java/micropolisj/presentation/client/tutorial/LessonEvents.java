package micropolisj.presentation.client.tutorial;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** What a lesson hears of its city: the monthly census and changed options. */
@RequiredArgsConstructor
final class LessonEvents implements CityListener {
  private final Runnable census;
  private final Runnable options;

  @Override
  public void censusChanged() {
    census.run();
  }

  @Override
  public void optionsChanged() {
    options.run();
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    // no step waits for a message
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // no step waits for a sound
  }

  @Override
  public void fundsChanged() {
    // comes in the middle of a tool action, whose end the front end reports
  }
}
