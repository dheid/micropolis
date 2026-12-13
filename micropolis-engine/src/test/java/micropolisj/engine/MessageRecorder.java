package micropolisj.engine;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import org.jspecify.annotations.Nullable;

/** Keeps the messages a city sends to its listeners. */
@Getter
public final class MessageRecorder implements CityListener {
  private final List<MicropolisMessage> messages = new ArrayList<>();

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    messages.add(message);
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
