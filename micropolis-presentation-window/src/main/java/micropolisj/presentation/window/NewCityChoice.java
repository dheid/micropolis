package micropolisj.presentation.window;

import java.util.Optional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.prompt.ScenarioChooser;
import micropolisj.presentation.client.prompt.UserPrompts;
import micropolisj.presentation.client.setting.LastCity;
import micropolisj.presentation.client.setting.UserSettings;

/** What happens when the player decides in the "new city" window. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class NewCityChoice {
  private final UserSettings settings;
  private final CityFiles files;
  private final UserPrompts prompts;
  private final ScenarioChooser scenarios;
  private final Runnable close;

  void play(City city) {
    settings.rememberDifficulty(city.getSettings().getOptions().gameLevel());
    files.started(city, Optional.empty());
    close.run();
  }

  void loadSample() {
    if (files.getSamples().open(prompts)) {
      close.run();
    }
  }

  void startScenario() {
    if (files.getScenarios().open(scenarios)) {
      close.run();
    }
  }

  boolean resume() {
    boolean opened = new LastCity(settings, files::openRecent).open();
    if (opened) {
      close.run();
    }
    return opened;
  }

  void load() {
    if (files.openChosen(prompts)) {
      close.run();
    }
  }
}
