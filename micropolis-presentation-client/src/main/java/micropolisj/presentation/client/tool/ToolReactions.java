package micropolisj.presentation.client.tool;

import java.util.concurrent.CompletionStage;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.DemolitionWarning;

/**
 * Passes what a tool causes on to the parts of the front end that react to it: the demolition
 * question, the zone status, the changed city, the messages, the sounds and the answer of the map.
 */
@RequiredArgsConstructor
public final class ToolReactions implements ToolFeedback {
  private final Function<DemolitionWarning, CompletionStage<Boolean>> demolitionAnswer;
  private final BiConsumer<Integer, Integer> zoneShown;
  private final Runnable cityChangeMarker;
  private final Consumer<MicropolisMessage> messageShown;
  private final BiConsumer<Sound, CityLocation> soundPlayed;
  private final BiConsumer<MicropolisTool, CityLocation> buildHeard;
  private final Consumer<CityLocation> growthHeard;
  private final BiConsumer<MicropolisTool, CityRect> toolAnswered;
  private final Runnable actionNoted;

  @Override
  public CompletionStage<Boolean> confirmDemolition(DemolitionWarning warning) {
    return demolitionAnswer.apply(warning);
  }

  @Override
  public void queried(int x, int y) {
    zoneShown.accept(x, y);
  }

  @Override
  public void built() {
    cityChangeMarker.run();
  }

  @Override
  public void message(MicropolisMessage message) {
    messageShown.accept(message);
  }

  @Override
  public void sound(Sound sound, CityLocation location) {
    soundPlayed.accept(sound, location);
  }

  @Override
  public void applied(MicropolisTool tool, CityRect area) {
    toolAnswered.accept(tool, area);
  }

  @Override
  public void playerActed() {
    actionNoted.run();
  }

  @Override
  public void builtWith(MicropolisTool tool, CityLocation location) {
    buildHeard.accept(tool, location);
  }

  @Override
  public void strokeGrew(CityLocation at) {
    growthHeard.accept(at);
  }
}
