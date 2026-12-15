package micropolisj.presentation.client.persistence;

import java.io.File;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.prompt.UserPrompts;

/**
 * Brings back an autosaved city. It is played as an unsaved one, so that saving never overwrites
 * the autosave.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class AutosaveRestore {
  private final CityFiles files;
  private final Autosave autosave;
  private final CityReader reader;
  private final UserPrompts prompts;
  private final SimulationPause simulation;
  private final UnsavedChanges changes;

  public boolean isPossible() {
    return autosave.hasSaves();
  }

  /** Lets the player pick an autosave, after offering to save the current city. */
  public void choose() {
    if (!files.mayDiscard()) {
      return;
    }
    simulation.whilePaused(
        () -> prompts.chooseAutosaveToOpen(autosave.directory()).ifPresent(this::restore));
  }

  private void restore(File file) {
    reader
        .read(file, prompts)
        .ifPresent(city -> {
          files.started(city, Optional.empty());
          changes.playerActed();
        });
  }
}
