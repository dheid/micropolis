package micropolisj.gameplay;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** Keeps the messages a city sends to its listeners. */
@Getter
public final class MessageRecorder implements CityListener {
  private final List<MicropolisMessage> messages = new ArrayList<>();
  private final List<CityLocation> messageLocations = new ArrayList<>();
  private final List<CityLocation> soundLocations = new ArrayList<>();

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    messages.add(message);
    if (loc != null) {
      messageLocations.add(loc);
    }
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    soundLocations.add(loc);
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
