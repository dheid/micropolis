package micropolisj.presentation.client.prompt;

import java.util.concurrent.CompletionStage;
import micropolisj.gameplay.Disaster;

/** Asks the player before something is destroyed that cannot be brought back. */
public interface DestructionPrompts {
  CompletionStage<Boolean> confirmDisaster(Disaster disaster);

  CompletionStage<Boolean> confirmDemolition();
}
