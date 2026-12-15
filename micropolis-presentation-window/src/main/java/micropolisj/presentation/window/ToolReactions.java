package micropolisj.presentation.window;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import micropolisj.presentation.client.tool.ToolFeedback;

/**
 * Passes what a tool causes on to the parts of the window that react to it: the demolition
 * question, the zone status, the changed city, the messages and the sounds.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class ToolReactions implements ToolFeedback {
  private final BooleanSupplier demolitionAnswer;
  private final BiConsumer<Integer, Integer> zoneShown;
  private final Runnable cityChangeMarker;
  private final Consumer<MicropolisMessage> messageShown;
  private final BiConsumer<Sound, CityLocation> soundPlayed;

  @Override
  public boolean confirmDemolition() {
    return demolitionAnswer.getAsBoolean();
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
}
