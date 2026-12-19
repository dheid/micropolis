package micropolisj.presentation.client.game;

import java.io.File;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.prompt.ScenarioChooser;
import micropolisj.presentation.client.prompt.UserPrompts;
import micropolisj.presentation.client.setting.LastCity;
import micropolisj.presentation.client.setting.UserSettings;

/**
 * What happens when the player decides in the "new city" window. Each choice that asks the player
 * completes once the window was closed, or the player kept it open.
 */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class NewCityChoice {
  private final UserSettings settings;
  private final CityFiles files;
  private final UserPrompts prompts;
  private final ScenarioChooser scenarios;
  private final Runnable close;

  public void play(City city) {
    settings.rememberDifficulty(city.getSettings().getOptions().gameLevel());
    files.started(city, Optional.empty());
    close.run();
  }

  public CompletionStage<Boolean> loadSample() {
    return closedIf(files.getSamples().open(prompts));
  }

  public CompletionStage<Boolean> startScenario() {
    return closedIf(files.getScenarios().open(scenarios));
  }

  /**
   * Continues the city played last.
   *
   * @return whether it was opened, once that is decided
   */
  public CompletionStage<Boolean> resume() {
    return closedIf(new LastCity(settings, files::openRecent).open());
  }

  /**
   * Continues the recent city whose file is at {@code path}; one that cannot be opened is
   * forgotten.
   *
   * @return whether it was opened, once that is decided
   */
  public CompletionStage<Boolean> continueCity(String path) {
    return closedIf(files.openRecent(new File(path)));
  }

  public CompletionStage<Boolean> load() {
    return closedIf(files.openChosen(prompts));
  }

  private CompletionStage<Boolean> closedIf(CompletionStage<Boolean> opened) {
    return opened.thenApply(done -> {
      if (done) {
        close.run();
      }
      return done;
    });
  }
}
