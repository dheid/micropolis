package micropolisj.presentation.client.game;

import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.Disasters;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.loop.SimulationLoop;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.DestructionPrompts;
import micropolisj.presentation.client.setting.UserSettings;

/** The changes the player makes to the running game through the menus. */
@RequiredArgsConstructor
public final class GameActions {
  private final Supplier<CitySettings> choices;
  private final Supplier<Disasters> disasters;
  private final UnsavedChanges changes;
  private final SimulationLoop simulation;
  private final UserSettings settings;
  private final Consumer<MicropolisMessage> messages;

  private final DestructionPrompts prompts;

  private Speed speedBeforePause = Speed.NORMAL;

  public void toggleAutoBudget() {
    changes.playerActed();
    choices.get().toggleAutoBudget();
  }

  public void toggleAutoBulldoze() {
    changes.playerActed();
    choices.get().toggleAutoBulldoze();
  }

  public void toggleAutoGo() {
    changes.playerActed();
    choices.get().toggleAutoGo();
  }

  public void toggleDisasters() {
    changes.playerActed();
    choices.get().toggleDisasters();
  }

  public void setDifficulty(int level) {
    choices.get().setGameLevel(level);
    settings.rememberDifficulty(level);
  }

  public void setSpeed(Speed speed) {
    simulation.stop();
    choices.get().setSpeed(speed);
    simulation.start();
  }

  /** Changes to the speed. Choosing the pause again resumes the game at the speed it had before. */
  public void chooseSpeed(Speed wanted) {
    Speed current = choices.get().getOptions().simSpeed();
    if (wanted == Speed.PAUSED && current == Speed.PAUSED) {
      setSpeed(speedBeforePause);
      return;
    }
    if (wanted == Speed.PAUSED) {
      speedBeforePause = current;
    }
    setSpeed(wanted);
  }

  /** Starts the disaster if the player confirms it; a single click must not damage the city. */
  public void invoke(Disaster disaster) {
    if (!simulation.askPaused(() -> prompts.confirmDisaster(disaster))) {
      return;
    }
    changes.playerActed();
    Disasters started = disasters.get();
    switch (disaster) {
      case FIRE -> started.fire();
      case FLOOD -> started.flood();
      case MONSTER -> started.monster();
      case MELTDOWN -> explainIfNotStarted(started.meltdown(), MicropolisMessage.NO_NUCLEAR_PLANTS);
      case TORNADO -> started.tornado();
      case EARTHQUAKE -> started.earthquake();
      case AIR_CRASH -> explainIfNotStarted(started.airCrash(), MicropolisMessage.NO_AIRPLANE);
    }
  }

  /** Tells the player why a disaster that found no target did not happen. */
  private void explainIfNotStarted(boolean started, MicropolisMessage explanation) {
    if (!started) {
      messages.accept(explanation);
    }
  }

  /** The player looks at the budget, which may change funding. */
  public void viewBudget(Runnable show) {
    changes.playerActed();
    show.run();
  }
}
