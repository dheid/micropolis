package micropolisj.presentation.window;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.timing.ScheduledTask;
import micropolisj.foundation.timing.Scheduler;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.simulation.Simulation;
import micropolisj.presentation.client.game.GameSimulation;
import micropolisj.subsystem.render.MicropolisDrawingArea;
import org.jspecify.annotations.Nullable;

/** Drives the simulation of the current city, and the screen shake during an earthquake. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class SimulationLoop implements GameSimulation {

  private final Scheduler scheduler;
  private final Supplier<Simulation> simulations;
  private final Supplier<CitySettings> choices;
  private final SimulationListener listener;
  private @Nullable ScheduledTask task;
  private boolean quaking;
  private int shakeStep;
  private static final int EARTHQUAKE_MILLIS = 3000;

  boolean isRunning() {
    return task != null;
  }

  /** Starts ticking; does nothing if the loop already runs or the game is paused. */
  @Override
  public void start() {
    Simulation simulated = simulations.get();
    CitySettings chosen = choices.get();
    Speed speed = chosen.getOptions().simSpeed();
    if (isRunning() || speed == Speed.PAUSED) {
      return;
    }
    if (quaking) {
      task =
          scheduler.repeat(
              EARTHQUAKE_MILLIS / MicropolisDrawingArea.SHAKE_STEPS, this::advanceEarthquake);
    } else {
      task =
          scheduler.repeat(
              speed.getAnimationDelay(),
              () -> tick(simulated, chosen, speed.getSimStepsPerUpdate()));
    }
  }

  @Override
  public void stop() {
    if (task != null) {
      task.cancel();
      task = null;
    }
  }

  /** Runs {@code action} with the simulation halted, for example while a dialog is open. */
  @Override
  public void whilePaused(Runnable action) {
    askPaused(() -> {
      action.run();
      return true;
    });
  }

  /**
   * Puts a question to the player with the simulation halted. The answer may end a pause, for
   * example in the budget dialog, so a game that was paused before is started too.
   */
  @Override
  public boolean askPaused(BooleanSupplier question) {
    boolean wasRunning = isRunning();
    boolean wasPaused = choices.get().getOptions().simSpeed() == Speed.PAUSED;
    stop();
    try {
      return question.getAsBoolean();
    } finally {
      if (wasRunning || wasPaused) {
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

  private void tick(Simulation simulated, CitySettings chosen, int steps) {
    for (int i = 0; i < steps; i++) {
      simulated.step().animate();
      if (!chosen.getOptions().autoBudget() && simulated.time().isBudgetTime()) {
        listener.budgetDue();
        return;
      }
    }
    listener.stepped();
  }
}
