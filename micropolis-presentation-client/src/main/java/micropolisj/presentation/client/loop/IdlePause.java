package micropolisj.presentation.client.loop;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.setting.Speed;

/**
 * Saves energy while nobody watches: stops the blinking of the map while the game is paused or the
 * window is minimized and, if the player wants it, halts the simulation while the window is
 * minimized or another application is in front. The chosen speed stays, so the game goes on as
 * before when the player comes back.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class IdlePause {
  private final SuspendableScheduler simulation;
  private final Consumer<Boolean> blinking;
  private final BooleanSupplier pauseInBackground;
  private final Supplier<Speed> speed;
  private final BiConsumer<Speed, Boolean> shown;
  private boolean minimized;
  private boolean inForeground = true;

  public void setMinimized(boolean minimized) {
    this.minimized = minimized;
    update();
  }

  public void setInForeground(boolean inForeground) {
    this.inForeground = inForeground;
    update();
  }

  /** Applies a changed speed or option. */
  public void update() {
    boolean suspended = pauseInBackground.getAsBoolean() && (minimized || !inForeground);
    if (suspended) {
      simulation.suspend();
    } else {
      simulation.resume();
    }
    shown.accept(speed.get(), suspended);
    blinking.accept(!suspended && !minimized && speed.get() != Speed.PAUSED);
  }
}
