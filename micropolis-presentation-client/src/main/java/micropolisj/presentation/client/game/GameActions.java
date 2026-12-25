package micropolisj.presentation.client.game;

import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CitySettings;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.Disasters;
import micropolisj.gameplay.event.MicropolisMessage;
import micropolisj.gameplay.move.DisasterMove;
import micropolisj.gameplay.move.PlayerMove;
import micropolisj.gameplay.setting.Speed;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.DestructionPrompts;
import micropolisj.presentation.client.setting.UserSettings;

/** The changes the player makes to the running game through the menus. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class GameActions {
  private final Supplier<CitySettings> choices;
  private final Supplier<Disasters> disasters;
  private final UnsavedChanges changes;
  private final GameSimulation simulation;
  private final UserSettings settings;
  private final Consumer<MicropolisMessage> messages;

  private final DestructionPrompts prompts;

  /** Gets each disaster the player orders, for the run. */
  private final Consumer<PlayerMove> moves;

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

  /** What the menus change of the mode of the city. */
  public ModeActions getModes() {
    return new ModeActions(choices, changes);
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

  /**
   * Starts the disaster if the player confirms it; a single click must not damage the city.
   *
   * @return whether the player confirmed it, once the disaster started
   */
  public CompletionStage<Boolean> invoke(Disaster disaster) {
    return simulation
        .pausedUntil(() -> prompts.confirmDisaster(disaster))
        .thenApply(confirmed -> {
          if (confirmed) {
            changes.playerActed();
            // before it strikes, so that what the city does then is noted after it
            moves.accept(new DisasterMove(disaster));
            new DisasterTrigger(disasters.get(), messages).trigger(disaster);
          }
          return confirmed;
        });
  }

  /** The player looks at the budget, which may change funding. */
  public void viewBudget(Runnable show) {
    changes.playerActed();
    show.run();
  }
}
