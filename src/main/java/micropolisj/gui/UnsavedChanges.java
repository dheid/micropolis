package micropolisj.gui;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;

/** Decides whether the player should be asked to save before the city is discarded. */
final class UnsavedChanges {
  /** How long the simulation may run untouched before its progress is worth saving. */
  private static final Duration UNATTENDED_LIMIT = Duration.ofSeconds(30);

  private final InstantSource clock;
  private Instant savedAt;
  private boolean dirtiedByPlayer;
  private boolean dirtiedBySimulation;

  UnsavedChanges(InstantSource clock) {
    this.clock = clock;
    this.savedAt = clock.instant();
  }

  void playerActed() {
    dirtiedByPlayer = true;
  }

  void simulationStepped() {
    dirtiedBySimulation = true;
  }

  void saved() {
    dirtiedByPlayer = false;
    dirtiedBySimulation = false;
    savedAt = clock.instant();
  }

  boolean needsSaving() {
    return dirtiedByPlayer
        || dirtiedBySimulation
            && Duration.between(savedAt, clock.instant()).compareTo(UNATTENDED_LIMIT) > 0;
  }
}
