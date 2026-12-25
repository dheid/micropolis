// This file is part of MicropolisJ.
// MicropolisJ is free software; you can redistribute it and/or modify
// it under the terms of the GNU GPLv3, with additional terms.
// See the README file, included in this distribution, for details.

package micropolisj.presentation.client.game;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.nio.file.Path;
import java.time.InstantSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import lombok.Getter;
import micropolisj.gameplay.City;
import micropolisj.presentation.client.history.PlayedHistory;
import micropolisj.presentation.client.map.MapView;
import micropolisj.presentation.client.persistence.Autosave;
import micropolisj.presentation.client.persistence.AutosaveFolder;
import micropolisj.presentation.client.persistence.CityFiles;
import micropolisj.presentation.client.persistence.CityHost;
import micropolisj.presentation.client.persistence.CityOrigin;
import micropolisj.presentation.client.persistence.NoSeenRuns;
import micropolisj.presentation.client.persistence.ScenarioStarts;
import micropolisj.presentation.client.persistence.SimulationPause;
import micropolisj.presentation.client.persistence.UnsavedChanges;
import micropolisj.presentation.client.prompt.FakePrompts;
import micropolisj.presentation.client.scenario.ScenarioAnnouncer;
import micropolisj.presentation.client.setting.FakePreferenceStore;
import micropolisj.presentation.client.setting.RecentCities;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.tutorial.Tutorial;
import micropolisj.presentation.client.tutorial.TutorialCities;
import micropolisj.presentation.client.tutorial.lesson.GettingStartedLesson;
import micropolisj.presentation.client.tutorial.lesson.LessonCatalog;

/** A "new city" window on a game whose settings are stored in memory. */
@Getter
final class TutorialWindow {
  private final City city = new City(new Random(1));
  private final FakePreferenceStore store = new FakePreferenceStore();
  private final UserSettings settings = new UserSettings(store);
  private final FakePrompts prompts = new FakePrompts();
  private final Tutorial tutorial = new Tutorial();
  private final List<String> closed = new ArrayList<>();
  private final CityFiles files;
  private final TutorialCities tutorials;

  TutorialWindow(Path dir) {
    CityHost host = new HostShowing(city);
    SimulationPause pause = new RunningPause();
    Autosave autosave =
        new Autosave(
            () -> new AutosaveFolder(dir),
            InstantSource.system(),
            Runnable::run,
            () -> host.city().getStorage(),
            () -> cityFile -> {},
            () -> () -> {},
            () -> true);
    files =
        new CityFiles(
            host,
            prompts,
            pause,
            new UnsavedChanges(),
            NoSeenRuns.memories(
                new RecentCities(settings, () -> {}),
                new PlayedHistory(host::city, () -> true, move -> {})),
            autosave,
            () -> new City(new Random(3)),
            new ScenarioStarts(() -> completedStage(Optional.empty()), () -> 1L),
            new ScenarioAnnouncer(() -> false, text -> {}));
    tutorials =
        new TutorialCities(
            () -> new City(new Random(2)),
            files::mayDiscard,
            next -> files.started(next, CityOrigin.unnamed()),
            tutorial,
            new MapView(120, 100, 16),
            () -> {});
  }

  /** The lesson the window offers first. */
  OfferedLesson lesson() {
    return tutorials.offer(LessonCatalog.ALL.getFirst());
  }

  /** A lesson for a test that starts none. */
  static OfferedLesson noLesson() {
    return new OfferedLesson(GettingStartedLesson.KEY, () -> {});
  }

  /** Opens the window, at the first start or from a running game. */
  NewCityChoice open(boolean firstStart) {
    return new NewCityChoice(
        settings,
        files,
        prompts,
        () -> completedStage(Optional.empty()),
        tutorials.offer(LessonCatalog.ALL.getFirst()),
        () -> closed.add("closed"),
        firstStart);
  }
}
