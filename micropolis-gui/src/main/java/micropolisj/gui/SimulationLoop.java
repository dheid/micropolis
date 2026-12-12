package micropolisj.gui;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import micropolisj.engine.Micropolis;
import micropolisj.engine.setting.Speed;
import micropolisj.gui.platform.Scheduler;
import micropolisj.gui.render.MicropolisDrawingArea;
import org.jspecify.annotations.Nullable;

/** Drives the simulation of the current city, and the screen shake during an earthquake. */
final class SimulationLoop {

  private final Scheduler scheduler;
  private final Supplier<Micropolis> city;
  private final Listener listener;
  private Scheduler.@Nullable Task task;
  private boolean quaking;
  private int shakeStep;
  private static final int EARTHQUAKE_MILLIS = 3000;

  /** What the loop tells the user interface. */
  interface Listener {
    /** The budget year is over and the player has to decide about it. */
    void budgetDue();

    void stepped();

    /** Shows frame {@code step} of the screen shake; 0 is the unshaken picture. */
    void shake(int step);
  }

  SimulationLoop(Scheduler scheduler, Supplier<Micropolis> city, Listener listener) {
    this.scheduler = scheduler;
    this.city = city;
    this.listener = listener;
  }

  boolean isRunning() {
    return task != null;
  }

  /** Starts ticking; does nothing if the loop already runs or the game is paused. */
  void start() {
    Micropolis engine = city.get();
    Speed speed = engine.getSimSpeed();
    if (isRunning() || speed == Speed.PAUSED) {
      return;
    }
    if (quaking) {
      task =
          scheduler.repeat(
              EARTHQUAKE_MILLIS / MicropolisDrawingArea.SHAKE_STEPS, this::advanceEarthquake);
    } else {
      task = scheduler.repeat(speed.animationDelay, () -> tick(engine, speed.simStepsPerUpdate));
    }
  }

  void stop() {
    if (task != null) {
      task.cancel();
      task = null;
    }
  }

  /** Runs {@code action} with the simulation halted, for example while a dialog is open. */
  void whilePaused(Runnable action) {
    askPaused(() -> {
      action.run();
      return true;
    });
  }

  /** Puts a question to the player with the simulation halted. */
  boolean askPaused(BooleanSupplier question) {
    boolean wasRunning = isRunning();
    stop();
    try {
      return question.getAsBoolean();
    } finally {
      if (wasRunning) {
        start();
      }
    }
  }

  void startEarthquake() {
    stop();
    quaking = true;
    shakeStep = 0;
    shakeOnce();
    start();
  }

  void cancelEarthquake() {
    boolean wasRunning = isRunning();
    stop();
    quaking = false;
    listener.shake(0);
    if (wasRunning) {
      start();
    }
  }

  private void shakeOnce() {
    shakeStep = (shakeStep + 1) % MicropolisDrawingArea.SHAKE_STEPS;
    listener.shake(shakeStep);
  }

  private void advanceEarthquake() {
    shakeOnce();
    if (shakeStep == 0) {
      stop();
      quaking = false;
      start();
    }
  }

  private void tick(Micropolis engine, int steps) {
    for (int i = 0; i < steps; i++) {
      engine.animate();
      if (!engine.isAutoBudget() && engine.isBudgetTime()) {
        listener.budgetDue();
        return;
      }
    }
    listener.stepped();
  }
}
