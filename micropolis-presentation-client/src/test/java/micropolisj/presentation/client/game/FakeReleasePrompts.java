package micropolisj.presentation.client.game;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.prompt.ReleasePrompts;

/** Answers the offer of a release the way a test tells it to, and notes the versions offered. */
@Getter
final class FakeReleasePrompts implements ReleasePrompts {
  @Setter private boolean accepted;
  private final List<String> offered = new ArrayList<>();

  @Override
  public CompletionStage<Boolean> confirmOpenRelease(String version) {
    offered.add(version);
    return CompletableFuture.completedStage(accepted);
  }
}
