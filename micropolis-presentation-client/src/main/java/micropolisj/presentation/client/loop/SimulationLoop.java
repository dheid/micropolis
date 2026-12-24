package micropolisj.presentation.client.loop;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;
import micropolisj.foundation.timing.ScheduledTask;
import micropolisj.foundation.timing.Scheduler;
import micropolisj.foundation.view.EarthquakeShake;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.simulation.Simulation;
import micropolisj.presentation.client.game.GameSimulation;
import org.jspecify.annotations.Nullable;

/** Drives the simulation of the current city, and the screen shake during an earthquake. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class SimulationLoop implements GameSimulation {

  private final Scheduler scheduler;
  private final Supplier<Simulation> simulations;
  private final Supplier<CitySettings> choices;
  private final SimulationListener listener;

  /** Whether the player is being asked something. */
  @Getter private final OpenQuestions questions = new OpenQuestions();

  private @Nullable ScheduledTask task;
  private boolean quaking;
  private int shakeStep;

  /**
   * The shortest time between two ticks in milliseconds; 0, the default, lets every speed tick at
   * its own delay. A change takes effect when the loop is started next ({@link #stop()}, then
   * {@link #start()}, as {@code GameActions.setSpeed} does it).
   */
  @Setter
  @Accessors(fluent = true)
  private int minimumTickMillis;

  private static final int EARTHQUAKE_MILLIS = 3000;

  public boolean isRunning() {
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
      repeat(EARTHQUAKE_MILLIS / EarthquakeShake.STEPS, this::advanceEarthquake);
    } else {
      LoopTick tick = LoopTick.forSpeed(speed, minimumTickMillis);
      repeat(tick.periodMillis(), () -> tick(simulated, chosen, tick.steps()));
    }
  }

  @Override
  public void stop() {
    if (task != null) {
      task.cancel();
      task = null;
      listener.tickPeriod(0);
    }
  }

  private void repeat(int periodMillis, Runnable action) {
    task =
        scheduler.repeat(
            periodMillis,
            () -> {
              listener.ticked();
              action.run();
            });
    listener.tickPeriod(periodMillis);
  }

  /** Runs {@code action} with the simulation halted, for example while a dialog is open. */
  @Override
  public void whilePaused(Runnable action) {
    pausedUntil(() -> {
      action.run();
      return CompletableFuture.completedStage(null);
    });
  }

  /**
   * Puts a question to the player with the simulation halted until the answer arrives. The answer
   * may end a pause, for example in the budget dialog, so a game that was paused before is started
   * too.
   */
  @Override
  public <T> CompletionStage<T> pausedUntil(Supplier<? extends CompletionStage<T>> question) {
    boolean wasPaused = choices.get().getOptions().simSpeed() == Speed.PAUSED;
    boolean starts = isRunning() || wasPaused;
    Runnable resume =
        () -> {
          if (starts) {
            start();
          }
          questions.close();
        };
    stop();
    questions.open();
    boolean asked = false;
    try {
      CompletionStage<T> answer = question.get().whenComplete((ignored, failure) -> resume.run());
      asked = true;
      return answer;
    } finally {
      // a question that fails at once must not leave the simulation halted either
      if (!asked) {
        resume.run();
      }
    }
  }

  public void startEarthquake() {
    stop();
    quaking = true;
    shakeStep = 0;
    shakeOnce();
    start();
  }

  public void cancelEarthquake() {
    boolean wasRunning = isRunning();
    stop();
    quaking = false;
    listener.shake(0);
    if (wasRunning) {
      start();
    }
  }

  private void shakeOnce() {
    shakeStep = (shakeStep + 1) % EarthquakeShake.STEPS;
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
