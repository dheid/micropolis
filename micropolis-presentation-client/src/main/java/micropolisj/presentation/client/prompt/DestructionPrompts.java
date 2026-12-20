package micropolisj.presentation.client.prompt;

import java.util.concurrent.CompletionStage;
import micropolisj.gameplay.Disaster;

/** Asks the player before something is destroyed that cannot be brought back. */
public interface DestructionPrompts {
  CompletionStage<Boolean> confirmDisaster(Disaster disaster);

  CompletionStage<Boolean> confirmDemolition();

  /** Returning to the checkpoint loses what the player did since the disaster. */
  CompletionStage<Boolean> confirmCheckpointRestore();
}
