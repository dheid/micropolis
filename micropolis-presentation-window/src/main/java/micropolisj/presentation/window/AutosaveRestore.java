package micropolisj.presentation.window;

import java.io.File;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.persistence.Autosave;
import micropolisj.presentation.client.persistence.CityReader;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.UserPrompts;

/**
 * Brings back an autosaved city. It is played as an unsaved one, so that saving never overwrites
 * the autosave.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class AutosaveRestore {
  private final CityFiles files;
  private final Autosave autosave;
  private final CityReader reader;
  private final UserPrompts prompts;
  private final SimulationLoop simulation;
  private final UnsavedChanges changes;

  boolean isPossible() {
    return autosave.hasSaves();
  }

  /** Lets the player pick an autosave, after offering to save the current city. */
  void choose() {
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
