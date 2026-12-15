package micropolisj.presentation.window;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.presentation.client.tool.ToolFeedback;

/** Records what the tools report and answers the question about demolitions. */
class RecordingToolFeedback implements ToolFeedback {
  static final String QUERY = "query";
  static final String BUILT_EVENT = "built";

  @Getter private final List<String> events = new ArrayList<>();
  @Setter private boolean demolitionConfirmed;

  @Override
  public boolean confirmDemolition() {
    events.add("demolish?");
    return demolitionConfirmed;
  }

  @Override
  public void queried(int x, int y) {
    events.add(QUERY);
  }

  @Override
  public void built() {
    events.add(BUILT_EVENT);
  }

  @Override
  public void message(MicropolisMessage message) {
    events.add(message.name());
  }

  @Override
  public void sound(Sound sound, CityLocation location) {
    events.add(sound.name());
  }
}
