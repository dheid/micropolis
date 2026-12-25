package micropolisj.presentation.client.game;

import java.io.File;
import java.util.concurrent.CompletionStage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.persistence.CityOrigin;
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
  private final OfferedLesson lesson;
  private final Runnable close;
  private final boolean firstStart;

  /**
   * Whether the window suggests the tutorial: at the first start of a player who has neither a city
   * to continue nor finished or declined it, and so may not know the game.
   */
  public boolean isTutorialSuggested() {
    return firstStart
        && settings.getRecentCities().isEmpty()
        && settings.getLessons().isNew(lesson.key());
  }

  /** Starts the lesson that the player chose, which need not be the suggested one. */
  public void startTutorial(OfferedLesson chosen) {
    chosen.start().run();
    close.run();
  }

  /** Plays a new city under {@code name}, which the player may change when saving it. */
  public void play(City city, String name) {
    settings.rememberDifficulty(city.getSettings().getOptions().gameLevel());
    playFixed(city, name);
  }

  /**
   * Plays the city of the map of the week or of a challenge, whose difficulty is not the player's
   * choice.
   */
  public void playFixed(City city, String name) {
    files.started(city, CityOrigin.ofName(name));
    declineTutorial();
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
        declineTutorial();
        close.run();
      }
      return done;
    });
  }

  // a player who plays another city at the first start is not asked again
  private void declineTutorial() {
    if (firstStart) {
      settings.getLessons().rememberDeclined(lesson.key());
    }
  }
}
