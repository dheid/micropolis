package micropolisj.presentation.client.persistence;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.io.File;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.gameplay.persistence.AtomicFile;
import micropolisj.presentation.client.prompt.ScenarioChooser;
import micropolisj.presentation.client.prompt.UserPrompts;
import micropolisj.presentation.client.scenario.ScenarioAnnouncer;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Saving and loading of the current city, including the question about unsaved changes. */
public final class CityFiles {

  private final CityHost game;
  private final UserPrompts prompts;
  private final SimulationPause simulation;
  private final UnsavedChanges changes;
  private final RecentCityRecorder recent;
  private final Autosave autosave;
  private final CityReader reader;
  private final TimelineStore timelines;

  @Getter(AccessLevel.PUBLIC)
  private final SampleCities samples;

  @Getter(AccessLevel.PUBLIC)
  private final ScenarioCities scenarios;

  private @Nullable File currentFile;

  private static final Logger LOG = LoggerFactory.getLogger(CityFiles.class);

  public CityFiles(
      CityHost game,
      UserPrompts prompts,
      SimulationPause simulation,
      UnsavedChanges changes,
      CityMemories memories,
      Autosave autosave,
      Supplier<City> cities,
      ScenarioChooser scenarioChooser,
      ScenarioAnnouncer announcer) {
    this.game = game;
    this.prompts = prompts;
    this.simulation = simulation;
    this.changes = changes;
    this.recent = memories.recent();
    this.autosave = autosave;
    this.timelines = memories.timelines();
    this.reader = new CityReader(cities);
    this.samples =
        new SampleCities(
            cities,
            simulation,
            this::mayDiscard,
            (city, title) -> {
              started(city, Optional.empty());
              game.named(Optional.of(title));
            },
            prompts);
    this.scenarios =
        new ScenarioCities(
            cities,
            simulation,
            this::mayDiscard,
            (city, scenario) -> {
              started(city, Optional.empty());
              game.named(Optional.of(scenario.getTitle()));
              announcer.announce(scenario);
            },
            scenarioChooser);
  }

  /** Makes the game show a city that is as saved as {@code file}, or new if there is none. */
  public void started(City city, Optional<File> file) {
    game.play(city);
    currentFile = file.orElse(null);
    autosave.restart();
    markSaved();
    file.ifPresent(each -> recent.remember(each.getPath()));
  }

  /** The city shown has nothing to lose. */
  public void markSaved() {
    changes.saved();
    game.named(Optional.ofNullable(currentFile).map(CityFileNames::name));
  }

  /**
   * Offers to save unsaved changes.
   *
   * @return whether the city may be discarded, once the player has decided
   */
  public CompletionStage<Boolean> mayDiscard() {
    if (!changes.isDirty()) {
      return completedStage(true);
    }
    return simulation.pausedUntil(() ->
        prompts
            .askSaveChanges()
            .thenCompose(choice ->
                switch (choice) {
                  case SAVE -> save();
                  case DISCARD -> completedStage(true);
                  case CANCEL -> completedStage(false);
                }));
  }

  /**
   * Saves to the file the city came from, asking for one if there is none yet.
   *
   * @return whether the city was saved, once the player has answered every question
   */
  public CompletionStage<Boolean> save() {
    if (currentFile == null) {
      return saveAs();
    }
    try {
      AtomicFile.write(currentFile.toPath(), game.city().getStorage()::save);
      timelines.saved(currentFile.toPath());
      markSaved();
      return completedStage(true);
    } catch (IOException e) {
      LOG.error("Cannot save city file {}", currentFile, e);
      return prompts
          .showError(CityFileNames.message("main.error_save_city", currentFile))
          .thenApply(closed -> false);
    }
  }

  /**
   * Saves to a file the player picks, after asking whether an existing one may be replaced.
   *
   * @return whether the city was saved, once the player has answered every question
   */
  public CompletionStage<Boolean> saveAs() {
    return simulation.pausedUntil(() ->
        prompts
            .chooseCityToSave()
            .thenCompose(chosen ->
                chosen
                    .map(CityFileNames::withExtension)
                    // asked here: the chooser does not know the extension yet
                    .map(file ->
                        file.exists()
                            ? prompts
                                .confirmReplace(file)
                                .thenCompose(
                                    replace -> replace ? saveTo(file) : completedStage(false))
                            : saveTo(file))
                    .orElseGet(() -> completedStage(false))));
  }

  /**
   * Lets the player pick a saved city, after offering to save the current one.
   *
   * @return whether a city was opened, once the player has decided
   */
  public CompletionStage<Boolean> load() {
    return mayDiscard()
        .thenCompose(discard -> discard ? openChosen(prompts) : completedStage(false));
  }

  /**
   * Opens a city picked with the given prompts.
   *
   * @return whether a city was opened, once the player has picked one or none
   */
  public CompletionStage<Boolean> openChosen(UserPrompts chooser) {
    return simulation.pausedUntil(() ->
        chooser
            .chooseCityToOpen()
            .thenCompose(chosen ->
                chosen.map(file -> open(file, chooser)).orElseGet(() -> completedStage(false))));
  }

  /**
   * Opens a city of the recent-cities list, which drops entries that cannot be opened.
   *
   * @return whether the city was opened, once the player has decided
   */
  public CompletionStage<Boolean> openRecent(File file) {
    return mayDiscard()
        .thenCompose(discard ->
            discard
                ? simulation.pausedUntil(() ->
                    open(file, prompts)
                        .thenApply(opened -> {
                          if (!opened) {
                            recent.forget(file.getPath());
                          }
                          return opened;
                        }))
                : completedStage(false));
  }

  private CompletionStage<Boolean> open(File file, UserPrompts errors) {
    return reader
        .read(file, errors)
        .thenApply(city -> {
          city.ifPresent(each -> {
            started(each, Optional.of(file));
            timelines.opened(file.toPath());
          });
          return city.isPresent();
        });
  }

  @SuppressWarnings("PMD.AvoidCatchingGenericException") // the player must learn about it
  private CompletionStage<Boolean> saveTo(File file) {
    currentFile = file;
    try {
      AtomicFile.write(file.toPath(), game.city().getStorage()::save);
    } catch (IOException | RuntimeException e) {
      LOG.error("Cannot save city file {}", file, e);
      return prompts
          .showError(CityFileNames.message("main.error_save_city", file))
          .thenApply(closed -> false);
    }
    timelines.saved(file.toPath());
    markSaved();
    recent.remember(file.getPath());
    return completedStage(true);
  }
}
