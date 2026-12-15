package micropolisj.presentation.window;

import lombok.AccessLevel;
import lombok.Getter;

/** Decides whether the player should be asked to save before the city is discarded. */
final class UnsavedChanges {
  @Getter(AccessLevel.PACKAGE)
  private boolean dirty;

  void playerActed() {
    dirty = true;
  }

  void simulationStepped() {
    dirty = true;
  }

  void saved() {
    dirty = false;
  }
}
