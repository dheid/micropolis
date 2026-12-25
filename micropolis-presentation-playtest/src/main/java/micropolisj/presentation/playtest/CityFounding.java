package micropolisj.presentation.playtest;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.util.Random;
import micropolisj.gameplay.City;
import micropolisj.gameplay.generation.InvalidTerrainSketchException;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.generation.TerrainSketch;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.presentation.client.persistence.NewRuns;
import micropolisj.presentation.client.scenario.ShippedScenario;
import micropolisj.presentation.playtest.protocol.CommandException;

/** The new cities a session can play, one method for each way to get one. */
final class CityFounding {

  private CityFounding() {}

  /** A city on a generated map. */
  static City onGeneratedMap(long seed, int difficulty) {
    City founded = new City(new Random(seed));
    new MapGenerator(founded.getCityMap(), founded.getRandom(), founded.getMapEvents())
        .generateNewCity(seed);
    setUp(founded, difficulty);
    NewRuns.begin(founded, RunStart.NEW_MAP, seed, seed);
    return founded;
  }

  /**
   * Begins the run anew with the choices of now, if it is still in its first week: a city is
   * founded in the classic mode here, so mode, rules and difficulty are chosen by commands after
   * it.
   */
  static void chosenAtStart(City city) {
    int week = city.getSimulation().time().getCityTime();
    city.getRun()
        .getState()
        .filter(run -> run.start() == RunStart.NEW_MAP && run.startWeek() == week)
        .ifPresent(run -> NewRuns.begin(city, run.start(), run.seed(), run.id()));
  }

  /** An empty city on the terrain of a sketch file. */
  static City onSketch(long seed, String file, CityFiles files) throws CommandException {
    City founded = new City(new Random(seed));
    try {
      try (BufferedReader in = new BufferedReader(new InputStreamReader(files.read(file), UTF_8))) {
        TerrainSketch sketch = TerrainSketch.parse(in.lines().toList());
        new MapGenerator(founded.getCityMap(), founded.getRandom(), founded.getMapEvents())
            .drawSketch(sketch);
      }
      files.loaded(file);
    } catch (IOException | UncheckedIOException | InvalidTerrainSketchException e) {
      throw new CommandException("cannot read terrain " + file + ": " + e.getMessage(), e);
    }
    setUp(founded, GameLevel.MIN_LEVEL);
    return founded;
  }

  /** The city of a scenario of the game, with its own date, funds and deadline. */
  static City ofScenario(long seed, Scenario scenario) {
    City founded = new City(new Random(seed));
    ShippedScenario.startIn(founded.getStorage(), scenario);
    return founded;
  }

  private static void setUp(City founded, int difficulty) {
    founded.getSettings().setGameLevel(difficulty);
    founded.getBudget().setTotalFunds(GameLevel.getStartingFunds(difficulty));
  }
}
