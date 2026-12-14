package micropolisj.engine;

import java.util.concurrent.atomic.AtomicInteger;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.foundation.map.CityLocation;
import org.jspecify.annotations.Nullable;

@Getter(AccessLevel.PACKAGE)
final class CountingCityListener implements CityListener {
  private final AtomicInteger fundsChanges = new AtomicInteger();

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    // nothing to do
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // nothing to do
  }

  @Override
  public void fundsChanged() {
    fundsChanges.incrementAndGet();
  }

  @Override
  public void optionsChanged() {
    // nothing to do
  }
}
