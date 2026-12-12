package micropolisj.gui;

/** Decides whether the player should be asked to save before the city is discarded. */
final class UnsavedChanges {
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

  boolean needsSaving() {
    return dirty;
  }
}
