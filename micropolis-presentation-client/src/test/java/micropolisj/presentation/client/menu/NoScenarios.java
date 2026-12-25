package micropolisj.presentation.client.menu;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.Optional;
import micropolisj.presentation.client.persistence.ScenarioStarts;

/** A player who picks no scenario. */
final class NoScenarios {
  private NoScenarios() {}

  static ScenarioStarts starts() {
    return new ScenarioStarts(() -> completedStage(Optional.empty()), () -> 1L);
  }
}
