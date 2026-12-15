package micropolisj.presentation.client.persistence;

import java.io.File;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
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
      RecentCityRecorder recent,
      Autosave autosave,
      Supplier<City> cities,
      ScenarioChooser scenarioChooser,
      ScenarioAnnouncer announcer) {
    this.game = game;
    this.prompts = prompts;
    this.simulation = simulation;
    this.changes = changes;
    this.recent = recent;
    this.autosave = autosave;
    this.reader = new CityReader(cities);
    this.samples =
        new SampleCities(
            cities,
            simulation::whilePaused,
            this::mayDiscard,
            (city, title) -> {
              started(city, Optional.empty());
              game.named(Optional.of(title));
            },
            prompts);
    this.scenarios =
        new ScenarioCities(
            cities,
            simulation::whilePaused,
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
   * @return whether the city may be discarded now
   */
  public boolean mayDiscard() {
    if (!changes.isDirty()) {
      return true;
    }
    AtomicBoolean discard = new AtomicBoolean();
    simulation.whilePaused(() ->
        discard.set(
            switch (prompts.askSaveChanges()) {
              case SAVE -> save();
              case DISCARD -> true;
              case CANCEL -> false;
            }));
    return discard.get();
  }

  /** Saves to the file the city came from, asking for one if there is none yet. */
  public boolean save() {
    if (currentFile == null) {
      return saveAs();
    }
    try {
      AtomicFile.write(currentFile.toPath(), game.city().getStorage()::save);
      markSaved();
      return true;
    } catch (IOException e) {
      LOG.error("Cannot save city file {}", currentFile, e);
      prompts.showError(CityFileNames.message("main.error_save_city", currentFile));
      return false;
    }
  }

  public boolean saveAs() {
    AtomicBoolean saved = new AtomicBoolean();
    simulation.whilePaused(() ->
        prompts
            .chooseCityToSave()
            .map(CityFileNames::withExtension)
            // asked here: the chooser does not know the extension yet
            .filter(file -> !file.exists() || prompts.confirmReplace(file))
            .ifPresent(file -> saved.set(saveTo(file))));
    return saved.get();
  }

  /** Lets the player pick a saved city, after offering to save the current one. */
  public void load() {
    if (mayDiscard()) {
      openChosen(prompts);
    }
  }

  /**
   * Opens a city picked with the given prompts.
   *
   * @return whether a city was opened
   */
  public boolean openChosen(UserPrompts chooser) {
    AtomicBoolean opened = new AtomicBoolean();
    simulation.whilePaused(
        () -> chooser.chooseCityToOpen().ifPresent(file -> opened.set(open(file, chooser))));
    return opened.get();
  }

  /**
   * Opens a city of the recent-cities list, which drops entries that cannot be opened.
   *
   * @return whether the city was opened
   */
  public boolean openRecent(File file) {
    if (!mayDiscard()) {
      return false;
    }
    AtomicBoolean opened = new AtomicBoolean();
    simulation.whilePaused(() -> {
      opened.set(open(file, prompts));
      if (!opened.get()) {
        recent.forget(file.getPath());
      }
    });
    return opened.get();
  }

  private boolean open(File file, UserPrompts errors) {
    Optional<City> city = reader.read(file, errors);
    city.ifPresent(each -> started(each, Optional.of(file)));
    return city.isPresent();
  }

  @SuppressWarnings("PMD.AvoidCatchingGenericException") // the player must learn about it
  private boolean saveTo(File file) {
    currentFile = file;
    try {
      AtomicFile.write(file.toPath(), game.city().getStorage()::save);
    } catch (IOException | RuntimeException e) {
      LOG.error("Cannot save city file {}", file, e);
      prompts.showError(CityFileNames.message("main.error_save_city", file));
      return false;
    }
    markSaved();
    recent.remember(file.getPath());
    return true;
  }
}
