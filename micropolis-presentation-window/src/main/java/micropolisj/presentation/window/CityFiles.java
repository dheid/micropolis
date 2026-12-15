package micropolisj.presentation.window;

import java.io.File;
import java.io.IOException;
import java.lang.System.Logger;
import java.lang.System.Logger.Level;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.persistence.Autosave;
import micropolisj.presentation.client.persistence.CityFileNames;
import micropolisj.presentation.client.persistence.CityHost;
import micropolisj.presentation.client.persistence.CityReader;
import micropolisj.presentation.client.persistence.SampleCities;
import micropolisj.presentation.client.persistence.ScenarioCities;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.ScenarioChooser;
import micropolisj.presentation.client.prompt.UserPrompts;
import org.jspecify.annotations.Nullable;

/** Saving and loading of the current city, including the question about unsaved changes. */
final class CityFiles {

  private final CityHost game;
  private final UserPrompts prompts;
  private final SimulationLoop simulation;
  private final UnsavedChanges changes;
  private final RecentCities recent;
  private final Autosave autosave;
  private final CityReader reader;

  @Getter(AccessLevel.PACKAGE)
  private final SampleCities samples;

  @Getter(AccessLevel.PACKAGE)
  private final ScenarioCities scenarios;

  private @Nullable File currentFile;

  private static final Logger LOG = System.getLogger(CityFiles.class.getName());

  CityFiles(
      CityHost game,
      UserPrompts prompts,
      SimulationLoop simulation,
      UnsavedChanges changes,
      RecentCities recent,
      Autosave autosave,
      Supplier<City> cities,
      ScenarioChooser scenarioChooser) {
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
            },
            scenarioChooser);
  }

  /** Makes the game show a city that is as saved as {@code file}, or new if there is none. */
  void started(City city, Optional<File> file) {
    game.play(city);
    currentFile = file.orElse(null);
    autosave.restart();
    markSaved();
    file.ifPresent(each -> recent.add(each.getPath()));
  }

  /** The city shown has nothing to lose. */
  void markSaved() {
    changes.saved();
    game.named(Optional.ofNullable(currentFile).map(CityFileNames::name));
  }

  /**
   * Offers to save unsaved changes.
   *
   * @return whether the city may be discarded now
   */
  boolean mayDiscard() {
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
  boolean save() {
    if (currentFile == null) {
      return saveAs();
    }
    try {
      game.city().getStorage().save(currentFile.toPath());
      markSaved();
      return true;
    } catch (IOException e) {
      LOG.log(Level.ERROR, "Cannot save city file " + currentFile, e);
      prompts.showError(CityFileNames.message("main.error_save_city", currentFile));
      return false;
    }
  }

  boolean saveAs() {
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
  void load() {
    if (mayDiscard()) {
      openChosen(prompts);
    }
  }

  /**
   * Opens a city picked with the given prompts.
   *
   * @return whether a city was opened
   */
  boolean openChosen(UserPrompts chooser) {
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
  boolean openRecent(File file) {
    if (!mayDiscard()) {
      return false;
    }
    AtomicBoolean opened = new AtomicBoolean();
    simulation.whilePaused(() -> {
      opened.set(open(file, prompts));
      if (!opened.get()) {
        recent.remove(file.getPath());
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
      game.city().getStorage().save(file.toPath());
    } catch (IOException | RuntimeException e) {
      LOG.log(Level.ERROR, "Cannot save city file " + file, e);
      prompts.showError(CityFileNames.message("main.error_save_city", file));
      return false;
    }
    markSaved();
    recent.add(file.getPath());
    return true;
  }
}
