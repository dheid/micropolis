package micropolisj.gui;

import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.engine.Disaster;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.setting.Speed;
import micropolisj.gui.prompt.DestructionPrompts;
import micropolisj.gui.setting.UserSettings;

/** The changes the player makes to the running game through the menus. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class GameActions {
  private final Supplier<Micropolis> city;
  private final UnsavedChanges changes;
  private final SimulationLoop simulation;
  private final UserSettings settings;
  private final Consumer<MicropolisMessage> messages;

  private final DestructionPrompts prompts;

  private Speed speedBeforePause = Speed.NORMAL;

  void toggleAutoBudget() {
    changes.playerActed();
    city.get().getSettings().toggleAutoBudget();
  }

  void toggleAutoBulldoze() {
    changes.playerActed();
    city.get().getSettings().toggleAutoBulldoze();
  }

  void toggleAutoGo() {
    changes.playerActed();
    city.get().getSettings().toggleAutoGo();
  }

  void toggleDisasters() {
    changes.playerActed();
    city.get().getSettings().toggleDisasters();
  }

  void setDifficulty(int level) {
    city.get().getSettings().setGameLevel(level);
    settings.rememberDifficulty(level);
  }

  void setSpeed(Speed speed) {
    simulation.stop();
    city.get().getSettings().setSpeed(speed);
    simulation.start();
  }

  /** Pauses the game, or resumes it at the speed it had before. */
  void togglePause() {
    Speed speed = city.get().getSettings().getOptions().simSpeed();
    if (speed == Speed.PAUSED) {
      setSpeed(speedBeforePause);
    } else {
      speedBeforePause = speed;
      setSpeed(Speed.PAUSED);
    }
  }

  /** Starts the disaster if the player confirms it; a single click must not damage the city. */
  void invoke(Disaster disaster) {
    if (!simulation.askPaused(() -> prompts.confirmDisaster(disaster))) {
      return;
    }
    changes.playerActed();
    Micropolis engine = city.get();
    switch (disaster) {
      case FIRE -> engine.getDisasters().fire();
      case FLOOD -> engine.getDisasters().flood();
      case MONSTER -> engine.getDisasters().monster();
      case MELTDOWN ->
          explainIfNotStarted(
              engine.getDisasters().meltdown(), MicropolisMessage.NO_NUCLEAR_PLANTS);
      case TORNADO -> engine.getDisasters().tornado();
      case EARTHQUAKE -> engine.getDisasters().earthquake();
      case AIR_CRASH ->
          explainIfNotStarted(engine.getDisasters().airCrash(), MicropolisMessage.NO_AIRPLANE);
    }
  }

  /** Tells the player why a disaster that found no target did not happen. */
  private void explainIfNotStarted(boolean started, MicropolisMessage explanation) {
    if (!started) {
      messages.accept(explanation);
    }
  }

  /** The player looks at the budget, which may change funding. */
  void viewBudget(Runnable show) {
    changes.playerActed();
    show.run();
  }
}
