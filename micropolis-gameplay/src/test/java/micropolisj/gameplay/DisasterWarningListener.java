package micropolisj.gameplay;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** Remembers what a probe reads in the city at the moment each disaster is announced. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Getter(AccessLevel.PACKAGE)
final class DisasterWarningListener implements CityListener {
  private final IntSupplier probe;
  private final List<Integer> probedAtWarning = new ArrayList<>();

  @Override
  public void disasterStarting() {
    probedAtWarning.add(probe.getAsInt());
  }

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
    // nothing to do
  }

  @Override
  public void optionsChanged() {
    // nothing to do
  }
}
