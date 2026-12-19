package micropolisj.presentation.client.prompt;

import java.util.concurrent.CompletionStage;

/** The question about a newer release of the game. */
@FunctionalInterface
public interface ReleasePrompts {

  /** Offers the release page of the newer version; completes with whether the player wants it. */
  CompletionStage<Boolean> confirmOpenRelease(String version);
}
