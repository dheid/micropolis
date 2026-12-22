package micropolisj.gameplay;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** Keeps the places of the messages about lost power that a city sends. */
@Getter
public final class PlacedMessages implements CityListener {
  private final List<CityLocation> places = new ArrayList<>();

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    if (message == MicropolisMessage.ZONES_LOST_POWER && loc != null) {
      places.add(loc);
    }
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // only messages are recorded
  }

  @Override
  public void fundsChanged() {
    // only messages are recorded
  }

  @Override
  public void optionsChanged() {
    // only messages are recorded
  }
}
