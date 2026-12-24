package micropolisj.presentation.client.loop;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import micropolisj.foundation.timing.SuspendableScheduler;
import micropolisj.gameplay.setting.Speed;

/**
 * Saves energy while nobody watches: stops the blinking of the map while the game is paused or out
 * of sight (window minimized, screen locked or off) and, if the player wants it, halts the
 * simulation while it is out of sight or another application is in front. It also tells whether the
 * game runs and whether the window is in sight, for what only moves while someone watches. The
 * chosen speed stays, so the game goes on as before when the player comes back.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class IdlePause {
  private final SuspendableScheduler simulation;
  private final Consumer<Boolean> blinking;
  private final BooleanSupplier pauseInBackground;
  private final Supplier<Speed> speed;
  private final BiConsumer<Speed, Boolean> shown;
  private final BiConsumer<Boolean, Boolean> watching;
  private boolean minimized;
  private boolean inForeground = true;
  private boolean sessionActive = true;
  private boolean screenAwake = true;
  private boolean savingBattery;

  /**
   * Is told with every update whether the speed is the pause and whether the game waits because it
   * is out of sight.
   */
  @Setter private BiConsumer<Boolean, Boolean> pauseListener = (paused, outOfSight) -> {};

  /**
   * Is told with every update whether the simulation is halted, by the speed or because nobody
   * watches.
   */
  @Setter private Consumer<Boolean> haltListener = halted -> {};

  /** Is told with every update whether the game runs and whether the window is in sight. */
  @Setter private BiConsumer<Boolean, Boolean> watchListener = (running, visible) -> {};

  public void setMinimized(boolean minimized) {
    this.minimized = minimized;
    update();
  }

  public void setInForeground(boolean inForeground) {
    this.inForeground = inForeground;
    update();
  }

  /** Follows the lock of the screen and a switch to another user. */
  public void followSession(boolean active) {
    sessionActive = active;
    update();
  }

  /** Follows the display, which the system turns off when nobody uses it. */
  public void followScreen(boolean awake) {
    screenAwake = awake;
    update();
  }

  /**
   * Follows whether the game saves battery, which halts the simulation while nobody watches
   * whatever the player chose for the pause in the background, and shows the bolt of the unpowered
   * zones steadily instead of blinking.
   */
  public void saveBattery(boolean saving) {
    savingBattery = saving;
    update();
  }

  /** Whether the window is in front, visible and on a screen that shows it. */
  public boolean isWatched() {
    return inForeground && !isOutOfSight();
  }

  /** Applies a changed speed or option. */
  public void update() {
    boolean outOfSight = isOutOfSight();
    boolean suspended = isSuspended();
    if (suspended) {
      simulation.suspend();
    } else {
      simulation.resume();
    }
    shown.accept(speed.get(), suspended);
    pauseListener.accept(speed.get() == Speed.PAUSED, suspended && outOfSight);
    haltListener.accept(suspended || speed.get() == Speed.PAUSED);
    boolean running = !suspended && speed.get() != Speed.PAUSED;
    watching.accept(running, !outOfSight);
    watchListener.accept(running, !outOfSight);
    blinking.accept(running && !outOfSight && !savingBattery);
  }

  private boolean isSuspended() {
    return (pauseInBackground.getAsBoolean() || savingBattery) && !isWatched();
  }

  private boolean isOutOfSight() {
    return minimized || !sessionActive || !screenAwake;
  }
}
