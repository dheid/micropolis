package micropolisj.presentation.client.persistence;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.io.File;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.prompt.UserPrompts;

/**
 * Brings back an autosaved city with its timeline. It is played as an unsaved one, so that saving
 * never overwrites the autosave.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class AutosaveRestore {
  private final CityFiles files;
  private final Autosave autosave;
  private final CityReader reader;
  private final UserPrompts prompts;
  private final SimulationPause simulation;
  private final UnsavedChanges changes;
  private final TimelineStore timelines;

  public boolean isPossible() {
    return autosave.hasSaves();
  }

  /**
   * Lets the player pick an autosave, after offering to save the current city.
   *
   * @return whether an autosave was brought back, once the player has decided
   */
  public CompletionStage<Boolean> choose() {
    return files
        .mayDiscard()
        .thenCompose(discard ->
            discard
                ? simulation.pausedUntil(() ->
                    prompts
                        .chooseAutosaveToOpen(autosave.directory())
                        .thenCompose(chosen ->
                            chosen.map(this::restore).orElseGet(() -> completedStage(false))))
                : completedStage(false));
  }

  private CompletionStage<Boolean> restore(File file) {
    return reader
        .read(file, prompts)
        .thenApply(city -> {
          city.ifPresent(each -> {
            files.started(each, Optional.empty());
            timelines.opened(file.toPath());
            changes.playerActed();
          });
          return city.isPresent();
        });
  }
}
