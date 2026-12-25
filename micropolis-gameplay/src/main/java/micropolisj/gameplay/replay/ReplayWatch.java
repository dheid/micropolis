package micropolisj.gameplay.replay;

import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.CityListener;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.event.Sound;
import org.jspecify.annotations.Nullable;

/** Hears what a replay waits for from its city: disasters that begin and messages. */
@RequiredArgsConstructor
final class ReplayWatch implements CityListener {

  private final Runnable beforeDisaster;
  private final Consumer<MicropolisMessage> onMessage;

  @Override
  public void disasterStarting() {
    beforeDisaster.run();
  }

  @Override
  public void cityMessage(MicropolisMessage message, @Nullable CityLocation loc) {
    onMessage.accept(message);
  }

  @Override
  public void citySound(Sound sound, CityLocation loc) {
    // a replay is silent
  }

  @Override
  public void fundsChanged() {
    // nothing to do: the moves say what the player did about the funds
  }

  @Override
  public void optionsChanged() {
    // nothing to do: the moves say what the player chose
  }
}
