package micropolisj.presentation.client.game;

import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.Disasters;
import micropolisj.gameplay.event.MicropolisMessage;

/** Starts a disaster the player chose, and explains one that finds no target. */
@RequiredArgsConstructor
final class DisasterTrigger {
  private final Disasters disasters;
  private final Consumer<MicropolisMessage> messages;

  void trigger(Disaster disaster) {
    switch (disaster) {
      case FIRE -> disasters.fire();
      case FLOOD -> disasters.flood();
      case MONSTER -> disasters.monster();
      case MELTDOWN ->
          explainIfNotStarted(disasters.meltdown(), MicropolisMessage.NO_NUCLEAR_PLANTS);
      case TORNADO -> disasters.tornado();
      case EARTHQUAKE -> disasters.earthquake();
      case AIR_CRASH -> explainIfNotStarted(disasters.airCrash(), MicropolisMessage.NO_AIRPLANE);
    }
  }

  private void explainIfNotStarted(boolean started, MicropolisMessage explanation) {
    if (!started) {
      messages.accept(explanation);
    }
  }
}
