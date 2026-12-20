package micropolisj.presentation.client.persistence;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.io.File;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.prompt.DestructionPrompts;
import micropolisj.presentation.client.prompt.UserPrompts;

/**
 * Brings back the checkpoint from before the last disaster after the player confirms. It is played
 * as an unsaved city, so that saving never overwrites a city the player saved.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class CheckpointRestore {
  private final CityFiles files;
  private final Checkpoint checkpoint;
  private final CityReader reader;
  private final UserPrompts prompts;
  private final DestructionPrompts confirmations;
  private final SimulationPause simulation;
  private final UnsavedChanges changes;

  public boolean isPossible() {
    return checkpoint.exists();
  }

  /**
   * Returns to the checkpoint if there is one and the player agrees to lose what came after it.
   *
   * @return whether the checkpoint was brought back, once the player has decided
   */
  public CompletionStage<Boolean> restore() {
    if (!isPossible()) {
      return completedStage(false);
    }
    return simulation.pausedUntil(() ->
        confirmations
            .confirmCheckpointRestore()
            .thenCompose(
                confirmed -> confirmed ? read(checkpoint.toFile()) : completedStage(false)));
  }

  private CompletionStage<Boolean> read(File file) {
    return reader
        .read(file, prompts)
        .thenApply(city -> {
          city.ifPresent(each -> {
            files.started(each, Optional.empty());
            changes.playerActed();
          });
          return city.isPresent();
        });
  }
}
