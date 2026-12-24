package micropolisj.presentation.client.tool;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.Getter;
import lombok.Setter;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;

/** Records what the tools report, so that tests can check it. */
public class RecordingToolFeedback implements ToolFeedback {
  static final String QUERY = "query";
  static final String BUILT_EVENT = "built";

  @Getter private final List<String> events = new ArrayList<>();

  /** How often the player was reported to have acted with a tool. */
  @Getter private int playerActions;

  /** The tools that were reported as used, each with its area, apart from the other events. */
  @Getter private final List<String> applications = new ArrayList<>();

  /** Where the pointer was each time the stroke grew, apart from the other events. */
  @Getter private final List<String> growths = new ArrayList<>();

  /** What the player was told before the last demolition question. */
  @Getter private DemolitionWarning warning = new DemolitionWarning(0, /* undoable= */ false);

  /** The answer to the demolition question; refused unless a test sets another. */
  @Setter
  private CompletionStage<Boolean> demolitionAnswer = CompletableFuture.completedStage(false);

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning asked) {
    warning = asked;
    return demolitionAnswer;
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

  @Override
  public void builtWith(MicropolisTool tool, CityLocation location) {
    events.add("built with " + tool.name());
  }

  @Override
  public void strokeGrew(CityLocation at) {
    growths.add(at.getX() + "," + at.getY());
  }

  @Override
  public void playerActed() {
    playerActions++;
  }

  @Override
  public void applied(MicropolisTool tool, CityRect area) {
    applications.add(tool.name() + " " + area);
  }
}
