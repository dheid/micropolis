package micropolisj.gameplay.replay;

import com.google.common.collect.Sets;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import micropolisj.gameplay.City;
import micropolisj.gameplay.CityOptions;
import micropolisj.gameplay.generation.MapGenerator;
import micropolisj.gameplay.run.RunStart;
import micropolisj.gameplay.run.RunState;
import micropolisj.gameplay.scenario.Scenario;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameLevel;
import micropolisj.gameplay.setting.GameMode;

/** How the city of a run is founded, the same in the game and in a replay. */
public final class RunFoundings {

  private RunFoundings() {}

  /** Generates the map that the seed stands for in a new city, and lets chance follow the seed. */
  public static void generateMap(City city, long seed) {
    city.getRun().plant(seed);
    new MapGenerator(city.getCityMap(), city.getRandom(), city.getMapEvents()).generateNewCity();
  }

  /** Makes the choices of the player for a city on a generated map, with its starting funds. */
  public static void choose(City city, GameMode mode, int level) {
    city.getSettings().setMode(mode);
    city.getSettings().setGameLevel(level);
    city.getBudget().setTotalFunds(GameLevel.getStartingFunds(level));
  }

  /** Begins a run in the week the city is in, with the level, mode and rules set in it now. */
  public static void begin(City city, RunStart start, long seed, long id) {
    CityOptions options = city.getSettings().getOptions();
    city.getRun()
        .begin(
            new RunState(
                id,
                start,
                seed,
                city.getSimulation().time().getCityTime(),
                options.gameLevel(),
                options.mode(),
                options.rules(),
                List.of()));
  }

  /** The city of a record at its start, with its run begun. */
  static City found(RunRecord record, Function<Scenario, InputStream> scenarioFiles)
      throws ReplayException {
    City city = new City(new Random(0));
    Scenario scenario = record.scenario();
    if (scenario == null) {
      generateMap(city, record.seed());
      choose(city, record.mode(), record.level());
      for (CityRule rule :
          Sets.symmetricDifference(city.getSettings().getOptions().rules(), record.rules())
              .immutableCopy()) {
        city.getSettings().switchRule(rule, record.rules().contains(rule));
      }
    } else {
      try (InputStream file = scenarioFiles.apply(scenario)) {
        city.getStorage().openScenario(file, scenario);
      } catch (IOException e) {
        throw new ReplayException(ReplayProblem.FAILED, "cannot read the scenario " + scenario, e);
      }
      city.getRun().plant(record.seed());
    }
    begin(city, record.start(), record.seed(), record.id());
    return city;
  }
}
