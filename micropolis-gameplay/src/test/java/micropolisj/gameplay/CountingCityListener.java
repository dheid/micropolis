package micropolisj.gameplay;

import java.util.concurrent.atomic.AtomicInteger;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

@Getter(AccessLevel.PACKAGE)
final class CountingCityListener implements CityListener {
  private final AtomicInteger fundsChanges = new AtomicInteger();
  private final AtomicInteger optionsChanges = new AtomicInteger();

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
    optionsChanges.incrementAndGet();
  }
}
