package micropolisj.presentation.client.persistence;

import lombok.Getter;

/** Decides whether the player should be asked to save before the city is discarded. */
public final class UnsavedChanges {
  @Getter private boolean dirty;

  public void playerActed() {
    dirty = true;
  }

  public void simulationStepped() {
    dirty = true;
  }

  public void saved() {
    dirty = false;
  }
}
