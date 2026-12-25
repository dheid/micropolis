package micropolisj.presentation.client.score.recording;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.presentation.client.history.PlayedHistory;
import org.jspecify.annotations.Nullable;

/** Keeps the city before a disaster, as the window does. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class DisasterKeeper implements CityListener {
  private final PlayedHistory history;

  @Override
  public void disasterStarting() {
    history.disasterStarting();
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    // only disasters count
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // only disasters count
  }

  @Override
  public void fundsChanged() {
    // only disasters count
  }

  @Override
  public void optionsChanged() {
    // only disasters count
  }
}
