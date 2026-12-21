package micropolisj.presentation.client.photo;

import java.util.concurrent.CompletableFuture;
import micropolisj.presentation.client.persistence.SimulationPause;
import org.jspecify.annotations.Nullable;

/** Halts the simulation for as long as photo mode is on, and restores the speed when it ends. */
public final class PhotoPause {
  private final SimulationPause pause;
  private @Nullable CompletableFuture<@Nullable Void> held;

  /** Follows {@code mode} from now on. */
  public PhotoPause(PhotoMode mode, SimulationPause pause) {
    this.pause = pause;
    mode.subscribe(() -> follow(mode.isActive()));
  }

  private void follow(boolean active) {
    if (active && held == null) {
      CompletableFuture<@Nullable Void> until = new CompletableFuture<>();
      held = until;
      pause.pausedUntil(() -> until);
    } else if (!active && held != null) {
      CompletableFuture<@Nullable Void> ended = held;
      held = null;
      ended.complete(null);
    }
  }
}
