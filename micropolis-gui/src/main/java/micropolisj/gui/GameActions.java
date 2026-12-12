package micropolisj.gui;

import java.util.function.Consumer;
import java.util.function.Supplier;
import micropolisj.engine.Disaster;
import micropolisj.engine.Micropolis;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.setting.Speed;
import micropolisj.gui.prompt.DestructionPrompts;
import micropolisj.gui.setting.UserSettings;

/** The changes the player makes to the running game through the menus. */
final class GameActions {
  private final Supplier<Micropolis> city;
  private final UnsavedChanges changes;
  private final SimulationLoop simulation;
  private final UserSettings settings;
  private final Consumer<MicropolisMessage> messages;

  private final DestructionPrompts prompts;

  GameActions(
      Supplier<Micropolis> city,
      UnsavedChanges changes,
      SimulationLoop simulation,
      UserSettings settings,
      Consumer<MicropolisMessage> messages,
      DestructionPrompts prompts) {
    this.city = city;
    this.changes = changes;
    this.simulation = simulation;
    this.settings = settings;
    this.messages = messages;
    this.prompts = prompts;
  }

  void toggleAutoBudget() {
    changes.playerActed();
    city.get().toggleAutoBudget();
  }

  void toggleAutoBulldoze() {
    changes.playerActed();
    city.get().toggleAutoBulldoze();
  }

  void toggleDisasters() {
    changes.playerActed();
    city.get().toggleDisasters();
  }

  void setDifficulty(int level) {
    city.get().setGameLevel(level);
    settings.rememberDifficulty(level);
  }

  void setSpeed(Speed speed) {
    simulation.stop();
    city.get().setSpeed(speed);
    simulation.start();
  }

  /** Starts the disaster if the player confirms it; a single click must not damage the city. */
  void invoke(Disaster disaster) {
    if (!simulation.askPaused(() -> prompts.confirmDisaster(disaster))) {
      return;
    }
    changes.playerActed();
    Micropolis engine = city.get();
    switch (disaster) {
      case FIRE -> engine.makeFire();
      case FLOOD -> engine.makeFlood();
      case MONSTER -> engine.makeMonster();
      case MELTDOWN -> {
        if (!engine.makeMeltdown()) {
          messages.accept(MicropolisMessage.NO_NUCLEAR_PLANTS);
        }
      }
      case TORNADO -> engine.makeTornado();
      case EARTHQUAKE -> engine.makeEarthquake();
    }
  }

  /** The player looks at the budget, which may change funding. */
  void viewBudget(Runnable show) {
    changes.playerActed();
    show.run();
  }
}
