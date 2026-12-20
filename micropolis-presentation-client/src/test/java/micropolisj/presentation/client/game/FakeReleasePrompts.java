package micropolisj.presentation.client.game;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.prompt.ReleasePrompts;

/**
 * Answers the questions about a release the way a test tells it to, and notes what was offered and
 * how often the player was asked about the check at the start.
 */
@Getter
final class FakeReleasePrompts implements ReleasePrompts {
  @Setter private boolean accepted;
  private final List<String> offered = new ArrayList<>();
  private int consentAsked;

  @Override
  public CompletionStage<Boolean> confirmOpenRelease(String version) {
    offered.add(version);
    return CompletableFuture.completedStage(accepted);
  }

  @Override
  public CompletionStage<Boolean> confirmStartupChecks() {
    consentAsked++;
    return CompletableFuture.completedStage(accepted);
  }
}
