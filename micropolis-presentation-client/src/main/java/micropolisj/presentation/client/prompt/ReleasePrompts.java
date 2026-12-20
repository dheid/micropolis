package micropolisj.presentation.client.prompt;

import java.util.concurrent.CompletionStage;

/** The questions about newer releases of the game. */
public interface ReleasePrompts {

  /** Offers the release page of the newer version; completes with whether the player wants it. */
  CompletionStage<Boolean> confirmOpenRelease(String version);

  /**
   * Asks once whether the game may look for a newer release when it starts; completes with whether
   * the player allows it.
   */
  CompletionStage<Boolean> confirmStartupChecks();
}
