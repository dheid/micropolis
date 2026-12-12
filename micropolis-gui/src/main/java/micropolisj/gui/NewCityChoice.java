package micropolisj.gui;

import java.util.Optional;
import micropolisj.engine.Micropolis;
import micropolisj.gui.prompt.UserPrompts;
import micropolisj.gui.setting.UserSettings;

/** What happens when the player decides in the "new city" window. */
final class NewCityChoice {
  private final UserSettings settings;
  private final CityFiles files;
  private final UserPrompts prompts;
  private final Runnable close;

  NewCityChoice(UserSettings settings, CityFiles files, UserPrompts prompts, Runnable close) {
    this.settings = settings;
    this.files = files;
    this.prompts = prompts;
    this.close = close;
  }

  void play(Micropolis city) {
    settings.rememberDifficulty(city.getGameLevel());
    files.started(city, Optional.empty());
    close.run();
  }

  void load() {
    if (files.openChosen(prompts)) {
      close.run();
    }
  }
}
