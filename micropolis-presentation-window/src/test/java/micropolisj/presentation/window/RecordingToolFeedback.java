package micropolisj.presentation.window;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;
import micropolisj.presentation.client.tool.ToolFeedback;

/** Records what the tools report and answers the question about demolitions. */
class RecordingToolFeedback implements ToolFeedback {
  static final String QUERY = "query";
  static final String BUILT_EVENT = "built";

  @Getter private final List<String> events = new ArrayList<>();
  @Setter private boolean demolitionConfirmed;

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    events.add("demolish?");
    return CompletableFuture.completedStage(demolitionConfirmed);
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
  public void builtWith(MicropolisTool tool, CityLocation location) {
    events.add("built with " + tool.name());
  }

  @Override
  public void strokeGrew(CityLocation at) {
    // no window test asks for it
  }

  @Override
  public void sound(Sound sound, CityLocation location) {
    events.add(sound.name());
  }
}
